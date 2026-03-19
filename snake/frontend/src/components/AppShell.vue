<template>
  <div>
    <header class="topbar">
      <div class="topbar__inner">
        <RouterLink class="brand" to="/game">SNAKE ARENA</RouterLink>
        <nav class="topbar__nav">
          <RouterLink to="/game">GAME</RouterLink>
          <RouterLink to="/leaderboard">RANK</RouterLink>
          <RouterLink v-if="authStore.isAuthenticated" to="/history">HISTORY</RouterLink>
        </nav>
        <div class="topbar__actions">
          <span v-if="authStore.user" class="topbar__user">{{ authStore.user.nickname }}</span>
          <RouterLink v-if="!authStore.isAuthenticated" class="ghost-btn" to="/login">LOGIN</RouterLink>
          <button v-else class="ghost-btn" type="button" @click="logout">LOGOUT</button>
        </div>
      </div>
    </header>
    <RouterView />
  </div>
</template>

<script setup>
import { useRouter } from "vue-router";
import { useAuthStore } from "../stores/auth";

const router = useRouter();
const authStore = useAuthStore();

function logout() {
  authStore.logout();
  router.push("/login");
}
</script>

<style scoped>
.topbar {
  position: sticky;
  top: 0;
  z-index: 10;
  background: rgba(191, 208, 146, 0.92);
  border-bottom: 4px solid #66784d;
  box-shadow: 0 6px 18px rgba(81, 96, 53, 0.14);
}

.topbar__inner {
  width: min(1100px, calc(100% - 32px));
  margin: 0 auto;
  min-height: 72px;
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 20px;
}

.brand {
  font-size: 1.15rem;
  font-weight: 700;
  letter-spacing: 0.12em;
  color: #243017;
}

.topbar__nav,
.topbar__actions {
  display: flex;
  align-items: center;
  gap: 12px;
}

.topbar__nav a {
  color: #32421f;
}

.topbar__user {
  color: #1d2a11;
  padding: 8px 12px;
  border: 3px solid #697a4e;
  background: rgba(217, 230, 180, 0.86);
}

@media (max-width: 768px) {
  .topbar__inner {
    width: calc(100% - 20px);
    min-height: 64px;
    flex-wrap: wrap;
    padding: 10px 0;
  }

  .topbar__nav {
    order: 3;
    width: 100%;
    justify-content: space-between;
  }
}
</style>
