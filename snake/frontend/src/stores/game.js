import { defineStore } from "pinia";

const BOARD_WIDTH = 20;
const BOARD_HEIGHT = 20;
const INITIAL_SPEED = 180;
const MIN_SPEED = 70;
const SCORE_PER_FOOD = 10;

const OPPOSITE_DIRECTION = {
  UP: "DOWN",
  DOWN: "UP",
  LEFT: "RIGHT",
  RIGHT: "LEFT"
};

function formatLocalDateTime(date) {
  const pad = (value) => String(value).padStart(2, "0");
  return `${date.getFullYear()}-${pad(date.getMonth() + 1)}-${pad(date.getDate())}T${pad(date.getHours())}:${pad(date.getMinutes())}:${pad(date.getSeconds())}`;
}

function createInitialSnake() {
  return [
    { x: 6, y: 10 },
    { x: 5, y: 10 },
    { x: 4, y: 10 }
  ];
}

function spawnFood(snake) {
  const occupied = new Set(snake.map((segment) => `${segment.x}:${segment.y}`));
  const freeCells = [];

  for (let y = 0; y < BOARD_HEIGHT; y += 1) {
    for (let x = 0; x < BOARD_WIDTH; x += 1) {
      const key = `${x}:${y}`;
      if (!occupied.has(key)) {
        freeCells.push({ x, y });
      }
    }
  }

  if (freeCells.length === 0) {
    return null;
  }

  return freeCells[Math.floor(Math.random() * freeCells.length)];
}

export const useGameStore = defineStore("game", {
  state: () => ({
    boardWidth: BOARD_WIDTH,
    boardHeight: BOARD_HEIGHT,
    snake: createInitialSnake(),
    food: null,
    direction: "RIGHT",
    pendingDirection: "RIGHT",
    score: 0,
    foodCount: 0,
    speedMs: INITIAL_SPEED,
    status: "idle",
    timerId: null,
    startedAt: null,
    endedAt: null,
    submitted: false
  }),
  getters: {
    isRunning: (state) => state.status === "running",
    canSubmit: (state) => state.status === "gameover" && !state.submitted
  },
  actions: {
    initialize() {
      this.resetGame();
    },
    resetGame() {
      this.clearTimer();
      this.snake = createInitialSnake();
      this.food = spawnFood(this.snake);
      this.direction = "RIGHT";
      this.pendingDirection = "RIGHT";
      this.score = 0;
      this.foodCount = 0;
      this.speedMs = INITIAL_SPEED;
      this.status = "idle";
      this.startedAt = null;
      this.endedAt = null;
      this.submitted = false;
    },
    startGame() {
      if (this.status === "running") {
        return;
      }
      if (this.status === "gameover") {
        this.resetGame();
      }
      if (!this.startedAt) {
        this.startedAt = new Date();
      }
      this.status = "running";
      this.startTimer();
    },
    pauseGame() {
      if (this.status !== "running") {
        return;
      }
      this.status = "paused";
      this.clearTimer();
    },
    restartGame() {
      this.resetGame();
      this.startGame();
    },
    clearTimer() {
      if (this.timerId) {
        window.clearInterval(this.timerId);
        this.timerId = null;
      }
    },
    startTimer() {
      this.clearTimer();
      this.timerId = window.setInterval(() => {
        this.tick();
      }, this.speedMs);
    },
    changeDirection(nextDirection) {
      const candidate = String(nextDirection || "").toUpperCase();
      if (!OPPOSITE_DIRECTION[candidate]) {
        return;
      }

      const referenceDirection = this.pendingDirection || this.direction;
      if (OPPOSITE_DIRECTION[referenceDirection] === candidate) {
        return;
      }

      this.pendingDirection = candidate;
    },
    tick() {
      if (this.status !== "running") {
        return;
      }

      if (OPPOSITE_DIRECTION[this.direction] !== this.pendingDirection) {
        this.direction = this.pendingDirection;
      }

      const head = this.snake[0];
      const nextHead = { x: head.x, y: head.y };

      if (this.direction === "UP") nextHead.y -= 1;
      if (this.direction === "DOWN") nextHead.y += 1;
      if (this.direction === "LEFT") nextHead.x -= 1;
      if (this.direction === "RIGHT") nextHead.x += 1;

      const eatsFood = this.food && nextHead.x === this.food.x && nextHead.y === this.food.y;
      const collisionBody = eatsFood ? this.snake : this.snake.slice(0, -1);
      const hitsWall =
        nextHead.x < 0 ||
        nextHead.x >= this.boardWidth ||
        nextHead.y < 0 ||
        nextHead.y >= this.boardHeight;
      const hitsSelf = collisionBody.some((segment) => segment.x === nextHead.x && segment.y === nextHead.y);

      if (hitsWall || hitsSelf) {
        this.finishGame();
        return;
      }

      const nextSnake = [nextHead, ...this.snake];

      if (eatsFood) {
        this.score += SCORE_PER_FOOD;
        this.foodCount += 1;
        this.food = spawnFood(nextSnake);
        this.speedMs = Math.max(MIN_SPEED, INITIAL_SPEED - this.foodCount * 7);
        this.snake = nextSnake;
        this.startTimer();
        if (!this.food) {
          this.finishGame();
        }
        return;
      }

      nextSnake.pop();
      this.snake = nextSnake;
    },
    finishGame() {
      this.clearTimer();
      this.status = "gameover";
      this.endedAt = new Date();
    },
    markSubmitted() {
      this.submitted = true;
    },
    buildScorePayload() {
      if (!this.startedAt || !this.endedAt) {
        return null;
      }

      return {
        score: this.score,
        durationSeconds: Math.max(0, Math.floor((this.endedAt.getTime() - this.startedAt.getTime()) / 1000)),
        foodCount: this.foodCount,
        startedAt: formatLocalDateTime(this.startedAt),
        endedAt: formatLocalDateTime(this.endedAt)
      };
    }
  }
});
