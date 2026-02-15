import request from "./request";

const baseURL = import.meta.env.VITE_API_BASE_URL || "/api";

export const dataApi = {
  // 导出待办Excel
  exportTodosExcel(startDate, endDate) {
    const token = localStorage.getItem("token");
    window.open(
      `${baseURL}/data/export/todos?format=excel&startDate=${startDate}&endDate=${endDate}`,
      "_blank",
    );
  },

  // 导出待办CSV
  exportTodosCsv(startDate, endDate) {
    const token = localStorage.getItem("token");
    window.open(
      `${baseURL}/data/export/todos?format=csv&startDate=${startDate}&endDate=${endDate}`,
      "_blank",
    );
  },

  // 导出小计Excel
  exportSummariesExcel(startDate, endDate) {
    const token = localStorage.getItem("token");
    window.open(
      `${baseURL}/data/export/summaries?startDate=${startDate}&endDate=${endDate}`,
      "_blank",
    );
  },

  // 创建备份
  createBackup() {
    return request.post("/data/backup");
  },

  // 恢复数据
  restoreBackup(file) {
    const formData = new FormData();
    formData.append("file", file);
    return request.post("/data/restore", formData, {
      headers: { "Content-Type": "multipart/form-data" },
    });
  },

  // 获取备份列表
  getBackupList() {
    return request.get("/data/backups");
  },
};

// 兼容旧的导出方式
export const exportData = async (format, startDate, endDate) => {
  const response = await request.get("/data/export", {
    params: { format, startDate, endDate },
    responseType: "blob",
  });
  return response;
};

export const backup = async () => {
  const response = await request.post("/data/backup", null, {
    responseType: "blob",
  });
  return response;
};

export const restore = (file) => {
  const formData = new FormData();
  formData.append("file", file);
  return request.post("/data/restore", formData, {
    headers: { "Content-Type": "multipart/form-data" },
  });
};
