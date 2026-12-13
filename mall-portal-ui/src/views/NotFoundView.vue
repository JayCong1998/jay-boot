<template>
  <section class="page-placeholder">
    <h1 class="page-placeholder__title">404 - 页面不存在</h1>
    <p class="page-placeholder__desc">您访问的页面不存在，请返回首页继续浏览。</p>
    <a-button type="primary" style="margin-top: 16px" @click="router.push('/user/home')">返回首页</a-button>
  </section>
</template>

<script setup lang="ts">
import { useRouter } from 'vue-router'

const router = useRouter()
</script>
