import { createRouter, createWebHistory } from "vue-router";
import { pinia } from "../stores";
import { useAuthStore } from "../stores/auth";
import GameView from "../views/GameView.vue";
import HistoryView from "../views/HistoryView.vue";
import LeaderboardView from "../views/LeaderboardView.vue";
import LoginView from "../views/LoginView.vue";
import RegisterView from "../views/RegisterView.vue";

const router = createRouter({
  history: createWebHistory(),
  routes: [
    { path: "/", redirect: "/game" },
    { path: "/login", component: LoginView, meta: { guestOnly: true } },
    { path: "/register", component: RegisterView, meta: { guestOnly: true } },
    { path: "/game", component: GameView, meta: { requiresAuth: true } },
    { path: "/leaderboard", component: LeaderboardView },
    { path: "/history", component: HistoryView, meta: { requiresAuth: true } }
  ]
});

router.beforeEach(async (to) => {
  const authStore = useAuthStore(pinia);
  if (!authStore.initialized) {
    await authStore.initialize();
  }

  if (to.meta.requiresAuth && !authStore.isAuthenticated) {
    return "/login";
  }

  if (to.meta.guestOnly && authStore.isAuthenticated) {
    return "/game";
  }

  return true;
});

export default router;
