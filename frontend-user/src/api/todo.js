import request from "./request";

export const getTodos = (params) => request.get("/todos", { params });

export const getTodoById = (id) => request.get(`/todos/${id}`);

export const createTodo = (data) => request.post("/todos", data);

export const updateTodo = (id, data) => request.put(`/todos/${id}`, data);

export const updateTodoStatus = (id, status) =>
  request.put(`/todos/${id}/status`, { status });

export const deleteTodo = (id) => request.delete(`/todos/${id}`);

export const getTrash = (params) => request.get("/todos/trash", { params });

export const restoreTodo = (id) => request.put(`/todos/${id}/restore`);

export const permanentDeleteTodo = (id) =>
  request.delete(`/todos/${id}/permanent`);

export const clearTrash = () => request.delete("/todos/trash/clear");

export const restoreAllTrash = () => request.put("/todos/trash/restore-all");

export const getTodoHistory = (id) => request.get(`/todos/${id}/history`);

export const getDueSoonTodos = () => request.get("/todos/due-soon");

// 别名
export const getDueSoon = getDueSoonTodos;
export const getMyTodos = getTodos;
