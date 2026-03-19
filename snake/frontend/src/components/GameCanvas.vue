<template>
  <canvas ref="canvasRef" :width="canvasSize" :height="canvasSize" class="game-canvas"></canvas>
</template>

<script setup>
import { computed, onMounted, ref, watch } from "vue";

const props = defineProps({
  snake: {
    type: Array,
    required: true
  },
  food: {
    type: Object,
    default: null
  },
  boardWidth: {
    type: Number,
    required: true
  },
  boardHeight: {
    type: Number,
    required: true
  }
});

const canvasRef = ref(null);
const cellSize = 22;
const canvasSize = computed(() => props.boardWidth * cellSize);

function drawRoundedPixel(ctx, x, y, size, color) {
  ctx.fillStyle = color;
  ctx.fillRect(x + 2, y + 2, size - 4, size - 4);
  ctx.clearRect(x + 2, y + 2, 1, 1);
  ctx.clearRect(x + size - 3, y + 2, 1, 1);
  ctx.clearRect(x + 2, y + size - 3, 1, 1);
  ctx.clearRect(x + size - 3, y + size - 3, 1, 1);
  ctx.fillStyle = color;
  ctx.fillRect(x + 3, y + 1, size - 6, 1);
  ctx.fillRect(x + 3, y + size - 2, size - 6, 1);
  ctx.fillRect(x + 1, y + 3, 1, size - 6);
  ctx.fillRect(x + size - 2, y + 3, 1, size - 6);
}

function draw() {
  const canvas = canvasRef.value;
  if (!canvas) {
    return;
  }

  const ctx = canvas.getContext("2d");
  ctx.clearRect(0, 0, canvas.width, canvas.height);
  ctx.imageSmoothingEnabled = false;

  for (let y = 0; y < props.boardHeight; y += 1) {
    for (let x = 0; x < props.boardWidth; x += 1) {
      ctx.fillStyle = (x + y) % 2 === 0 ? "#b7cb89" : "#a5ba79";
      ctx.fillRect(x * cellSize, y * cellSize, cellSize, cellSize);
    }
  }

  if (props.food) {
    const fx = props.food.x * cellSize;
    const fy = props.food.y * cellSize;
    drawRoundedPixel(ctx, fx, fy, cellSize, "#263117");
    ctx.clearRect(fx + 7, fy + 7, 8, 8);
    ctx.fillStyle = "#263117";
    ctx.fillRect(fx + 10, fy + 3, 2, 4);
    ctx.fillRect(fx + 12, fy + 2, 3, 2);
  }

  props.snake.forEach((segment, index) => {
    const sx = segment.x * cellSize;
    const sy = segment.y * cellSize;
    drawRoundedPixel(ctx, sx, sy, cellSize, index === 0 ? "#1f2913" : "#334222");

    if (index === 0) {
      ctx.fillStyle = "#b9cc8e";
      ctx.fillRect(sx + 6, sy + 8, 3, 3);
      ctx.fillRect(sx + 13, sy + 8, 3, 3);
    }
  });
}

watch(
  () => [props.snake, props.food, props.boardWidth, props.boardHeight],
  () => draw(),
  { deep: true, immediate: true }
);

onMounted(() => draw());
</script>

<style scoped>
.game-canvas {
  display: block;
  width: min(100%, 480px);
  aspect-ratio: 1;
  border: 6px solid #4b5d35;
  background: #adc37c;
  image-rendering: pixelated;
  box-shadow:
    inset 0 0 0 4px #7d935c,
    inset 0 0 42px rgba(209, 232, 168, 0.52);
}
</style>
