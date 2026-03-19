<template>
  <section class="page-shell">
    <div class="card board-card">
      <h1 class="section-title">最高分排行榜</h1>
      <p class="muted">按用户历史最高分排序，分数相同则按最早达成时间靠前。</p>
      <p v-if="errorMessage" class="error-text">{{ errorMessage }}</p>
      <div class="table-wrap">
        <table class="data-table">
          <thead>
            <tr>
              <th>#</th>
              <th>昵称</th>
              <th>最高分</th>
              <th>食物数</th>
              <th>时长(s)</th>
              <th>达成时间</th>
            </tr>
          </thead>
          <tbody>
            <tr v-for="(item, index) in rows" :key="`${item.userId}-${index}`">
              <td>{{ index + 1 }}</td>
              <td>{{ item.nickname }}</td>
              <td>{{ item.bestScore }}</td>
              <td>{{ item.bestFoodCount }}</td>
              <td>{{ item.bestDurationSeconds }}</td>
              <td>{{ formatTime(item.achievedAt) }}</td>
            </tr>
            <tr v-if="!rows.length">
              <td colspan="6" class="muted">暂无成绩数据</td>
            </tr>
          </tbody>
        </table>
      </div>
    </div>
  </section>
</template>

<script setup>
import { onMounted, ref } from "vue";
import { leaderboardApi } from "../api/score";

const rows = ref([]);
const errorMessage = ref("");

function formatTime(value) {
  return value ? value.replace("T", " ") : "-";
}

async function loadLeaderboard() {
  errorMessage.value = "";
  try {
    const response = await leaderboardApi({ limit: 20 });
    rows.value = response.data;
  } catch (error) {
    errorMessage.value = error.message;
  }
}

onMounted(loadLeaderboard);
</script>

<style scoped>
.board-card {
  padding: 24px;
}
</style>
