<template>
  <section class="form-card card">
    <h1 class="section-title">登录游戏</h1>
    <p class="muted">登录后可以保存战绩并进入排行榜。</p>
    <form class="form-grid" @submit.prevent="submit">
      <label>
        用户名
        <input v-model.trim="form.username" placeholder="请输入用户名" />
      </label>
      <label>
        密码
        <input v-model="form.password" type="password" placeholder="请输入密码" />
      </label>
      <p v-if="errorMessage" class="error-text">{{ errorMessage }}</p>
      <button class="primary-btn" type="submit" :disabled="loading">
        {{ loading ? "登录中..." : "登录" }}
      </button>
      <RouterLink class="muted" to="/register">没有账号？去注册</RouterLink>
    </form>
  </section>
</template>

<script setup>
import { reactive, ref } from "vue";
import { useRouter } from "vue-router";
import { useAuthStore } from "../stores/auth";

const router = useRouter();
const authStore = useAuthStore();
const loading = ref(false);
const errorMessage = ref("");
const form = reactive({
  username: "",
  password: ""
});

async function submit() {
  loading.value = true;
  errorMessage.value = "";
  try {
    await authStore.login(form);
    router.push("/game");
  } catch (error) {
    errorMessage.value = error.message;
  } finally {
    loading.value = false;
  }
}
</script>
