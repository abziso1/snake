import { defineStore } from "pinia";
import { loginApi, meApi, registerApi } from "../api/auth";

export const useAuthStore = defineStore("auth", {
  state: () => ({
    token: localStorage.getItem("snake_token") || "",
    user: JSON.parse(localStorage.getItem("snake_user") || "null"),
    initialized: false
  }),
  getters: {
    isAuthenticated: (state) => Boolean(state.token)
  },
  actions: {
    async initialize() {
      if (!this.token) {
        this.initialized = true;
        return;
      }

      try {
        const response = await meApi();
        this.user = response.data;
        localStorage.setItem("snake_user", JSON.stringify(this.user));
      } catch (error) {
        this.logout();
      } finally {
        this.initialized = true;
      }
    },
    async login(payload) {
      const response = await loginApi(payload);
      this.token = response.data.token;
      this.user = response.data.user;
      localStorage.setItem("snake_token", this.token);
      localStorage.setItem("snake_user", JSON.stringify(this.user));
      return response.data;
    },
    async register(payload) {
      return registerApi(payload);
    },
    async refreshProfile() {
      if (!this.token) {
        return null;
      }
      const response = await meApi();
      this.user = response.data;
      localStorage.setItem("snake_user", JSON.stringify(this.user));
      return this.user;
    },
    patchBestScore(score) {
      if (!this.user) {
        return;
      }
      const bestScore = Math.max(this.user.bestScore || 0, score);
      this.user = { ...this.user, bestScore };
      localStorage.setItem("snake_user", JSON.stringify(this.user));
    },
    logout() {
      this.token = "";
      this.user = null;
      this.initialized = true;
      localStorage.removeItem("snake_token");
      localStorage.removeItem("snake_user");
    }
  }
});
