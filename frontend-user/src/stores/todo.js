import { defineStore } from "pinia";
import { ref } from "vue";
import * as todoApi from "@/api/todo";

export const useTodoStore = defineStore("todo", () => {
  const todos = ref([]);
  const total = ref(0);
  const loading = ref(false);
  const dueSoonTodos = ref([]);

  // 状态选项
  const statusOptions = [
    { value: "NOT_STARTED", label: "未开始" },
    { value: "IN_PROGRESS", label: "进行中" },
    { value: "COMPLETED", label: "已完成" },
    { value: "CANCELLED", label: "已取消" },
  ];

  // 优先级选项
  const priorityOptions = [
    { value: "HIGH", label: "高" },
    { value: "MEDIUM", label: "中" },
    { value: "LOW", label: "低" },
  ];

  // 重复选项
  const repeatOptions = [
    { value: "NONE", label: "不重复" },
    { value: "DAILY", label: "每日重复" },
    { value: "WEEKLY", label: "每周重复" },
    { value: "MONTHLY", label: "每月重复" },
  ];

  // 获取状态标签
  const getStatusLabel = (status) => {
    const opt = statusOptions.find((o) => o.value === status);
    return opt ? opt.label : status;
  };

  // 获取优先级标签
  const getPriorityLabel = (priority) => {
    const opt = priorityOptions.find((o) => o.value === priority);
    return opt ? opt.label : priority;
  };

  const fetchTodos = async (params = {}) => {
    loading.value = true;
    try {
      const res = await todoApi.getTodos(params);
      todos.value = res.data.records;
      total.value = res.data.total;
    } finally {
      loading.value = false;
    }
  };

  const fetchDueSoonTodos = async () => {
    try {
      const res = await todoApi.getDueSoonTodos();
      dueSoonTodos.value = res.data || [];
    } catch (e) {
      dueSoonTodos.value = [];
    }
  };

  const createTodo = async (data) => {
    await todoApi.createTodo(data);
  };

  const updateTodo = async (id, data) => {
    await todoApi.updateTodo(id, data);
  };

  const updateStatus = async (id, status) => {
    await todoApi.updateTodoStatus(id, status);
  };

  const deleteTodo = async (id) => {
    await todoApi.deleteTodo(id);
  };

  return {
    todos,
    total,
    loading,
    dueSoonTodos,
    statusOptions,
    priorityOptions,
    repeatOptions,
    getStatusLabel,
    getPriorityLabel,
    fetchTodos,
    fetchDueSoonTodos,
    createTodo,
    updateTodo,
    updateStatus,
    deleteTodo,
  };
});
