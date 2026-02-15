import { defineStore } from "pinia";
import { ref } from "vue";
import { authApi } from "@/api/auth";
import router from "@/router";

export const useAuthStore = defineStore("auth", () => {
  const isAuthenticated = ref(false);
  const isInitialized = ref(false);
  const username = ref("");
  const statusChecked = ref(false);

  // 检查认证状态
  async function checkStatus() {
    try {
      const res = await authApi.getStatus();
      isInitialized.value = res.data.initialized;
      isAuthenticated.value = res.data.authenticated;
      username.value = res.data.username || "";
    } catch (error) {
      console.error("检查状态失败", error);
    } finally {
      statusChecked.value = true;
    }
  }

  // 初始化密码
  async function setup(password) {
    await authApi.setup(password);
    isInitialized.value = true;
  }

  // 登录
  async function login(password, rememberMe) {
    const res = await authApi.login(password, rememberMe);
    localStorage.setItem("token", res.data.token);
    isAuthenticated.value = true;
    username.value = res.data.username;
    router.push("/");
  }

  // 登出
  async function logout() {
    try {
      await authApi.logout();
    } finally {
      localStorage.removeItem("token");
      isAuthenticated.value = false;
      username.value = "";
      router.push("/login");
    }
  }

  // 修改密码
  async function changePassword(oldPassword, newPassword) {
    await authApi.changePassword(oldPassword, newPassword);
  }

  return {
    isAuthenticated,
    isInitialized,
    username,
    statusChecked,
    checkStatus,
    setup,
    login,
    logout,
    changePassword,
  };
});
