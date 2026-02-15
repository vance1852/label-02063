import { defineStore } from "pinia";
import { ref } from "vue";
import { tagApi } from "@/api/tag";
import { ElMessage } from "element-plus";

export const useTagStore = defineStore("tag", () => {
  const tags = ref([]);
  const loading = ref(false);

  // 加载标签列表
  async function loadTags() {
    loading.value = true;
    try {
      const res = await tagApi.list();
      tags.value = res.data;
    } catch (error) {
      console.error("加载标签失败", error);
    } finally {
      loading.value = false;
    }
  }

  // 创建标签
  async function createTag(data) {
    await tagApi.create(data);
    ElMessage.success("标签创建成功");
    await loadTags();
  }

  // 更新标签
  async function updateTag(id, data) {
    await tagApi.update(id, data);
    ElMessage.success("标签更新成功");
    await loadTags();
  }

  // 删除标签
  async function deleteTag(id) {
    await tagApi.delete(id);
    ElMessage.success("标签已删除");
    await loadTags();
  }

  // 根据ID获取标签
  function getTagById(id) {
    return tags.value.find((t) => t.id === id);
  }

  // 根据ID列表获取标签
  function getTagsByIds(ids) {
    return tags.value.filter((t) => ids.includes(t.id));
  }

  return {
    tags,
    loading,
    loadTags,
    createTag,
    updateTag,
    deleteTag,
    getTagById,
    getTagsByIds,
  };
});
