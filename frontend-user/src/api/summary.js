import request from "./request";

export const getTodayStats = () => request.get("/summaries/today");

export const getTrend = (type) =>
  request.get("/summaries/trend", { params: { type } });

export const getSummaries = (startDate, endDate) =>
  request.get("/summaries", { params: { startDate, endDate } });

export const saveSummary = (data) => request.post("/summaries", data);

export const updateSummary = (id, data) =>
  request.put(`/summaries/${id}`, data);

export const deleteSummary = (id) => request.delete(`/summaries/${id}`);
