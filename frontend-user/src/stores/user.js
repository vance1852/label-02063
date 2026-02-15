import { defineStore } from "pinia";
import { ref } from "vue";
import { getCurrentUser } from "@/api/auth";

export const useUserStore = defineStore("user", () => {
  const token = ref("");
  const user = ref(null);

  const setToken = (t) => {
    token.value = t;
    localStorage.setItem("token", t);
  };

  const clearToken = () => {
    token.value = "";
    user.value = null;
    localStorage.removeItem("token");
  };

  const fetchCurrentUser = async () => {
    try {
      const res = await getCurrentUser();
      user.value = res.data;
    } catch (e) {
      clearToken();
    }
  };

  return {
    token,
    user,
    setToken,
    clearToken,
    fetchCurrentUser,
  };
});
