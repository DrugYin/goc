<script setup>
import HeaderNav from '@/components/HeaderNav.vue'
import { RouterView } from 'vue-router'
</script>

<template>
  <div class="main">
    <HeaderNav />
    <el-scrollbar height="100vh">
      <div class="content">
        <RouterView />
      </div>
    </el-scrollbar>
  </div>
  <div class="footer">
    <div>
      所有内容来自互联网，仅供学习参考使用
    </div>
  </div>
</template>

<style>
:root {
  --header-height: 62px;
}

.main {
  height: 100%;
}

.content {
  position: relative;
  max-width: 100%;
  width: 100%;
  min-height: calc(100vh - var(--header-height));
  min-width: 320px;
  padding: 0;
  margin: 0;
  box-sizing: border-box;
}

.footer {
  text-align: center;
  font-size: 12px;
  color: #999;
  padding: 10px;
}

</style>
