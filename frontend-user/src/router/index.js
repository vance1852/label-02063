import { createRouter, createWebHistory } from "vue-router";
import { useUserStore } from "@/stores/user";

const routes = [
  {
    path: "/login",
    name: "Login",
    component: () => import("@/views/Login.vue"),
    meta: { requiresAuth: false },
  },
  {
    path: "/",
    component: () => import("@/views/Layout.vue"),
    meta: { requiresAuth: true },
    children: [
      {
        path: "",
        name: "Home",
        component: () => import("@/views/Home.vue"),
      },
      {
        path: "todos",
        name: "Todos",
        component: () => import("@/views/Todos.vue"),
      },
      {
        path: "pomodoro",
        name: "Pomodoro",
        component: () => import("@/views/Pomodoro.vue"),
      },
      {
        path: "pomodoro-history",
        name: "PomodoroHistory",
        component: () => import("@/views/PomodoroHistory.vue"),
      },
      {
        path: "summary",
        name: "Summary",
        component: () => import("@/views/Summary.vue"),
      },
      {
        path: "trash",
        name: "Trash",
        component: () => import("@/views/Trash.vue"),
      },
      {
        path: "data",
        name: "Data",
        component: () => import("@/views/Data.vue"),
      },
      {
        path: "settings",
        name: "Settings",
        component: () => import("@/views/Settings.vue"),
      },
    ],
  },
];

const router = createRouter({
  history: createWebHistory(),
  routes,
});

router.beforeEach((to, from, next) => {
  const token =
    localStorage.getItem("token") || sessionStorage.getItem("token");

  if (to.meta.requiresAuth !== false && !token) {
    next("/login");
  } else if (to.path === "/login" && token) {
    next("/");
  } else {
    next();
  }
});

export default router;
