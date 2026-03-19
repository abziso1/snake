<template>
  <aside class="card score-panel">
    <h2 class="section-title">当前战况</h2>
    <div class="score-panel__grid">
      <div>
        <span class="muted">状态</span>
        <strong>{{ statusText }}</strong>
      </div>
      <div>
        <span class="muted">分数</span>
        <strong>{{ score }}</strong>
      </div>
      <div>
        <span class="muted">已吃食物</span>
        <strong>{{ foodCount }}</strong>
      </div>
      <div>
        <span class="muted">当前最高分</span>
        <strong>{{ bestScore }}</strong>
      </div>
      <div>
        <span class="muted">速度</span>
        <strong>{{ speedMs }} ms</strong>
      </div>
    </div>
    <p class="muted">操作：方向键 / WASD，开始后可暂停或重新开始。</p>
  </aside>
</template>

<script setup>
import { computed } from "vue";

const props = defineProps({
  status: {
    type: String,
    required: true
  },
  score: {
    type: Number,
    required: true
  },
  foodCount: {
    type: Number,
    required: true
  },
  bestScore: {
    type: Number,
    required: true
  },
  speedMs: {
    type: Number,
    required: true
  }
});

const statusText = computed(() => {
  const map = {
    idle: "未开始",
    running: "进行中",
    paused: "已暂停",
    gameover: "已结束"
  };
  return map[props.status] || props.status;
});
</script>

<style scoped>
.score-panel {
  padding: 24px;
}

.score-panel__grid {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 16px;
  margin-bottom: 18px;
}

.score-panel__grid div {
  display: grid;
  gap: 6px;
}

.score-panel__grid strong {
  font-size: 1.2rem;
}
</style>
