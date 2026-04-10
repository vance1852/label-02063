import request from "./request";

export const startPomodoro = (data) => request.post("/pomodoros/start", data);

export const completePomodoro = (id) =>
  request.post(`/pomodoros/${id}/complete`);

export const interruptPomodoro = (id) =>
  request.post(`/pomodoros/${id}/interrupt`);

export const getPomodoroHistory = (params) =>
  request.get("/pomodoros/history", { params });

export const getPomodoroTodayStats = () =>
  request.get("/pomodoros/today-stats");
