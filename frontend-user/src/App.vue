<template>
  <router-view />
</template>

<script setup>
import { onMounted } from 'vue'
import { useUserStore } from '@/stores/user'

const userStore = useUserStore()

onMounted(() => {
  // 从存储中恢复 token（优先 localStorage，其次 sessionStorage）
  const token = userStore.initToken()
  if (token) {
    userStore.fetchCurrentUser()
  }
})
</script>
