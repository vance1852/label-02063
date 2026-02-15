import request from "./request";

export const getTags = () => request.get("/tags");

export const createTag = (data) => request.post("/tags", data);

export const updateTag = (id, data) => request.put(`/tags/${id}`, data);

export const deleteTag = (id) => request.delete(`/tags/${id}`);

export const tagApi = {
  list: getTags,
  create: createTag,
  update: updateTag,
  delete: deleteTag,
};
