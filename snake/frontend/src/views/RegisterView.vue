<template>
  <section class="form-card card">
    <h1 class="section-title">创建账号</h1>
    <p class="muted">注册后可以保存每一局成绩并参与排行榜。</p>
    <form class="form-grid" @submit.prevent="submit">
      <label>
        用户名
        <input v-model.trim="form.username" placeholder="4-20 位字母、数字或下划线" />
      </label>
      <label>
        昵称
        <input v-model.trim="form.nickname" placeholder="输入显示昵称" />
      </label>
      <label>
        密码
        <input v-model="form.password" type="password" placeholder="6-32 位密码" />
      </label>
      <p v-if="errorMessage" class="error-text">{{ errorMessage }}</p>
      <p v-if="successMessage" class="success-text">{{ successMessage }}</p>
      <button class="primary-btn" type="submit" :disabled="loading">
        {{ loading ? "注册中..." : "注册" }}
      </button>
      <RouterLink class="muted" to="/login">已有账号？去登录</RouterLink>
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
const successMessage = ref("");
const form = reactive({
  username: "",
  nickname: "",
  password: ""
});

async function submit() {
  loading.value = true;
  errorMessage.value = "";
  successMessage.value = "";
  try {
    await authStore.register(form);
    successMessage.value = "注册成功，正在跳转登录页。";
    window.setTimeout(() => {
      router.push("/login");
    }, 800);
  } catch (error) {
    errorMessage.value = error.message;
  } finally {
    loading.value = false;
  }
}
</script>
