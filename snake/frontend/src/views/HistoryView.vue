<template>
  <section class="page-shell">
    <div class="card board-card">
      <h1 class="section-title">我的历史成绩</h1>
      <p class="muted">按时间倒序展示，方便回看每一局。</p>
      <p v-if="errorMessage" class="error-text">{{ errorMessage }}</p>
      <div class="table-wrap">
        <table class="data-table">
          <thead>
            <tr>
              <th>分数</th>
              <th>食物数</th>
              <th>时长(s)</th>
              <th>开始时间</th>
              <th>结束时间</th>
            </tr>
          </thead>
          <tbody>
            <tr v-for="item in rows" :key="item.id">
              <td>{{ item.score }}</td>
              <td>{{ item.foodCount }}</td>
              <td>{{ item.durationSeconds }}</td>
              <td>{{ formatTime(item.startedAt) }}</td>
              <td>{{ formatTime(item.endedAt) }}</td>
            </tr>
            <tr v-if="!rows.length">
              <td colspan="5" class="muted">还没有成绩，先去玩一局。</td>
            </tr>
          </tbody>
        </table>
      </div>
      <div class="pager">
        <button class="ghost-btn" type="button" @click="changePage(-1)" :disabled="current <= 1">上一页</button>
        <span class="muted">第 {{ current }} 页 / 共 {{ totalPages }} 页</span>
        <button class="ghost-btn" type="button" @click="changePage(1)" :disabled="current >= totalPages">下一页</button>
      </div>
    </div>
  </section>
</template>

<script setup>
import { computed, onMounted, ref } from "vue";
import { historyApi } from "../api/score";

const rows = ref([]);
const current = ref(1);
const size = ref(10);
const total = ref(0);
const errorMessage = ref("");

const totalPages = computed(() => Math.max(1, Math.ceil(total.value / size.value)));

function formatTime(value) {
  return value ? value.replace("T", " ") : "-";
}

async function loadHistory() {
  errorMessage.value = "";
  try {
    const response = await historyApi({ current: current.value, size: size.value });
    rows.value = response.data.records;
    total.value = response.data.total;
  } catch (error) {
    errorMessage.value = error.message;
  }
}

async function changePage(step) {
  const nextPage = current.value + step;
  if (nextPage < 1 || nextPage > totalPages.value) {
    return;
  }
  current.value = nextPage;
  await loadHistory();
}

onMounted(loadHistory);
</script>

<style scoped>
.board-card {
  padding: 24px;
}

.pager {
  display: flex;
  align-items: center;
  justify-content: flex-end;
  gap: 12px;
  margin-top: 20px;
}
</style>
