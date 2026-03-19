<template>
  <section class="gameboy-page">
    <div class="gameboy-shell">
      <p class="gameboy-title">SNAKE GAME</p>

      <div class="gameboy-console">
        <div class="score-strip">
          <div class="score-box">
            <span class="score-label">SCORE</span>
            <strong>{{ displayScore }}</strong>
          </div>
          <div class="score-box">
            <span class="score-label">BEST</span>
            <strong>{{ displayBestScore }}</strong>
          </div>
        </div>

        <div class="screen-frame">
          <GameCanvas
            :snake="gameStore.snake"
            :food="gameStore.food"
            :board-width="gameStore.boardWidth"
            :board-height="gameStore.boardHeight"
          />

          <div class="screen-overlay">
            <div class="status-line">
              <span>{{ statusText }}</span>
              <span>FOOD {{ String(gameStore.foodCount).padStart(2, "0") }}</span>
            </div>

            <div v-if="gameStore.status === 'idle'" class="hint-panel">
              <p>PRESS START</p>
              <span>ARROWS / WASD</span>
            </div>

            <div v-if="gameStore.status === 'paused'" class="hint-panel">
              <p>PAUSED</p>
              <span>PRESS START</span>
            </div>

            <div v-if="gameStore.status === 'gameover'" class="result-panel">
              <p>GAME OVER</p>
              <span>SCORE {{ displayScore }}</span>
              <span>FOOD {{ String(gameStore.foodCount).padStart(2, "0") }}</span>
              <button class="console-btn" type="button" @click="submitScore" :disabled="submitting || !gameStore.canSubmit">
                {{ submitting ? "SAVING" : gameStore.submitted ? "SAVED" : "SAVE SCORE" }}
              </button>
              <em v-if="resultMessage" :class="resultError ? 'retro-error' : 'retro-success'">{{ resultMessage }}</em>
            </div>
          </div>
        </div>

        <div class="control-row">
          <div class="action-cluster">
            <button class="console-btn" type="button" @click="handleStart">
              {{ gameStore.status === "paused" ? "RESUME" : "START" }}
            </button>
            <button class="console-btn console-btn--muted" type="button" @click="gameStore.pauseGame">PAUSE</button>
            <button class="console-btn console-btn--muted" type="button" @click="gameStore.restartGame">RESET</button>
          </div>

          <div class="dpad" aria-label="Direction controls">
            <button class="dpad-btn dpad-btn--up" type="button" @click="changeDirection('UP')">▲</button>
            <button class="dpad-btn dpad-btn--left" type="button" @click="changeDirection('LEFT')">◀</button>
            <button class="dpad-btn dpad-btn--down" type="button" @click="changeDirection('DOWN')">▼</button>
            <button class="dpad-btn dpad-btn--right" type="button" @click="changeDirection('RIGHT')">▶</button>
          </div>
        </div>
      </div>

      <div class="meta-panel">
        <div class="meta-item">
          <span>STATUS</span>
          <strong>{{ statusText }}</strong>
        </div>
        <div class="meta-item">
          <span>SPEED</span>
          <strong>{{ gameStore.speedMs }} MS</strong>
        </div>
        <div class="meta-item">
          <span>PLAYER</span>
          <strong>{{ authStore.user?.nickname || "PLAYER" }}</strong>
        </div>
      </div>
    </div>
  </section>
</template>

<script setup>
import { computed, onBeforeUnmount, onMounted, ref } from "vue";
import { saveScoreApi } from "../api/score";
import GameCanvas from "../components/GameCanvas.vue";
import { useAuthStore } from "../stores/auth";
import { useGameStore } from "../stores/game";

const authStore = useAuthStore();
const gameStore = useGameStore();
const submitting = ref(false);
const resultMessage = ref("");
const resultError = ref(false);

const statusText = computed(() => {
  const map = {
    idle: "STANDBY",
    running: "RUNNING",
    paused: "PAUSED",
    gameover: "GAME OVER"
  };
  return map[gameStore.status] || gameStore.status;
});

const displayScore = computed(() => String(gameStore.score).padStart(4, "0"));
const displayBestScore = computed(() => String(authStore.user?.bestScore || 0).padStart(4, "0"));

function changeDirection(direction) {
  gameStore.changeDirection(direction);
}

function handleKeydown(event) {
  const keyMap = {
    ArrowUp: "UP",
    ArrowDown: "DOWN",
    ArrowLeft: "LEFT",
    ArrowRight: "RIGHT",
    w: "UP",
    s: "DOWN",
    a: "LEFT",
    d: "RIGHT"
  };

  const direction = keyMap[event.key];
  if (direction) {
    event.preventDefault();
    changeDirection(direction);
  }

  if (event.key === " ") {
    event.preventDefault();
    if (gameStore.status === "running") {
      gameStore.pauseGame();
    } else {
      handleStart();
    }
  }
}

function handleStart() {
  resultMessage.value = "";
  resultError.value = false;
  gameStore.startGame();
}

async function submitScore() {
  const payload = gameStore.buildScorePayload();
  if (!payload || !gameStore.canSubmit) {
    return;
  }

  submitting.value = true;
  resultMessage.value = "";
  resultError.value = false;
  try {
    await saveScoreApi(payload);
    gameStore.markSubmitted();
    authStore.patchBestScore(payload.score);
    resultMessage.value = "SCORE SAVED";
  } catch (error) {
    resultError.value = true;
    resultMessage.value = error.message;
  } finally {
    submitting.value = false;
  }
}

onMounted(() => {
  gameStore.initialize();
  window.addEventListener("keydown", handleKeydown);
});

onBeforeUnmount(() => {
  gameStore.clearTimer();
  window.removeEventListener("keydown", handleKeydown);
});
</script>

<style scoped>
.gameboy-page {
  min-height: calc(100vh - 72px);
  padding: 24px 16px 56px;
}

.gameboy-shell {
  width: min(760px, 100%);
  margin: 0 auto;
  display: grid;
  gap: 18px;
}

.gameboy-title {
  margin: 0;
  text-align: center;
  font-size: clamp(2rem, 4vw, 3.3rem);
  letter-spacing: 0.14em;
  color: #1f2914;
  text-shadow: 4px 4px 0 rgba(82, 100, 54, 0.28);
}

.gameboy-console {
  padding: 18px 18px 26px;
  border: 6px solid #617348;
  background:
    linear-gradient(180deg, rgba(221, 238, 182, 0.9), rgba(170, 193, 128, 0.95)),
    repeating-linear-gradient(90deg, rgba(132, 153, 98, 0.08) 0 3px, transparent 3px 7px);
  box-shadow:
    inset 0 0 0 4px #9eb47b,
    0 24px 40px rgba(74, 94, 49, 0.28);
}

.score-strip {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 10px;
  margin-bottom: 12px;
}

.score-box {
  min-height: 82px;
  padding: 10px 14px;
  display: grid;
  align-content: center;
  gap: 6px;
  border: 5px solid #5b6944;
  background: rgba(193, 212, 149, 0.92);
  color: #202713;
}

.score-box strong {
  font-size: clamp(1.8rem, 4vw, 3rem);
  letter-spacing: 0.08em;
}

.score-label {
  font-size: 0.75rem;
  letter-spacing: 0.18em;
}

.screen-frame {
  position: relative;
  padding: 14px;
  border: 6px solid #566743;
  background: #acc07e;
  box-shadow: inset 0 0 0 4px #7e9360;
}

.screen-overlay {
  position: absolute;
  inset: 14px;
  display: flex;
  flex-direction: column;
  justify-content: space-between;
  pointer-events: none;
  padding: 8px 10px;
}

.status-line {
  display: flex;
  justify-content: space-between;
  font-size: 0.8rem;
  letter-spacing: 0.14em;
  color: #27301a;
  opacity: 0.9;
}

.hint-panel,
.result-panel {
  align-self: center;
  justify-self: center;
  display: grid;
  gap: 8px;
  padding: 10px 14px;
  text-align: center;
  color: #27301a;
  background: rgba(194, 212, 153, 0.92);
  border: 4px solid #607045;
  pointer-events: auto;
}

.hint-panel p,
.result-panel p,
.result-panel span,
.result-panel em {
  margin: 0;
}

.result-panel {
  min-width: 220px;
}

.control-row {
  margin-top: 18px;
  display: flex;
  align-items: flex-end;
  justify-content: space-between;
  gap: 16px;
}

.action-cluster {
  display: flex;
  gap: 10px;
  flex-wrap: wrap;
}

.console-btn {
  min-width: 112px;
  padding: 12px 16px;
  border: 4px solid #344121;
  background: #5f7141;
  color: #ebf2d5;
  box-shadow: inset 0 -4px 0 rgba(22, 31, 11, 0.28);
}

.console-btn--muted {
  background: #778b56;
}

.console-btn:disabled {
  opacity: 0.65;
  cursor: not-allowed;
}

.dpad {
  display: grid;
  grid-template-columns: 62px 62px 62px;
  grid-template-rows: 62px 62px 62px;
  grid-template-areas:
    ". up ."
    "left center right"
    ". down .";
  align-items: center;
  justify-items: center;
}

.dpad::before {
  content: "";
  grid-area: center;
  width: 48px;
  height: 48px;
  background: #2e381d;
  border: 4px solid #18200e;
}

.dpad-btn {
  width: 58px;
  height: 58px;
  border: 4px solid #273116;
  background: #4f6134;
  color: #eef3dc;
  font-size: 1.3rem;
  line-height: 1;
}

.dpad-btn--up {
  grid-area: up;
}

.dpad-btn--left {
  grid-area: left;
}

.dpad-btn--down {
  grid-area: down;
}

.dpad-btn--right {
  grid-area: right;
}

.meta-panel {
  display: grid;
  grid-template-columns: repeat(3, minmax(0, 1fr));
  gap: 12px;
}

.meta-item {
  padding: 12px 14px;
  border: 4px solid #66784d;
  background: rgba(199, 214, 159, 0.78);
  color: #222b15;
  display: grid;
  gap: 6px;
}

.meta-item span {
  font-size: 0.72rem;
  letter-spacing: 0.16em;
}

.retro-error {
  color: #6b1f1f;
}

.retro-success {
  color: #1d4d25;
}

@media (max-width: 720px) {
  .gameboy-page {
    padding-inline: 10px;
  }

  .gameboy-console {
    padding: 12px 12px 18px;
  }

  .control-row {
    flex-direction: column;
    align-items: center;
  }

  .action-cluster {
    justify-content: center;
  }

  .meta-panel {
    grid-template-columns: 1fr;
  }
}
</style>
