import { defineStore } from "pinia";
import { ref } from "vue";
import { getCurrentUser } from "@/api/auth";

export const useUserStore = defineStore("user", () => {
  const token = ref("");
  const user = ref(null);

  /**
   * 设置 token
   * @param t token 字符串
   * @param rememberMe 是否记住登录，true 存 localStorage，false 存 sessionStorage
   */
  const setToken = (t, rememberMe = true) => {
    token.value = t;
    if (rememberMe) {
      localStorage.setItem("token", t);
      sessionStorage.removeItem("token");
    } else {
      sessionStorage.setItem("token", t);
      localStorage.removeItem("token");
    }
  };

  const clearToken = () => {
    token.value = "";
    user.value = null;
    localStorage.removeItem("token");
    sessionStorage.removeItem("token");
  };

  /**
   * 初始化 token（从存储中恢复）
   */
  const initToken = () => {
    const savedToken =
      localStorage.getItem("token") || sessionStorage.getItem("token");
    if (savedToken) {
      token.value = savedToken;
    }
    return savedToken;
  };

  const fetchCurrentUser = async () => {
    try {
      const res = await getCurrentUser();
      user.value = res.data;
    } catch (e) {
      // 只有在 401 错误时才清除 token
      if (e.response?.status === 401) {
        clearToken();
      }
      throw e;
    }
  };

  return {
    token,
    user,
    setToken,
    clearToken,
    initToken,
    fetchCurrentUser,
  };
});
