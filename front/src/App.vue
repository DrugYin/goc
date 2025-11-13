<script setup>
// import HeaderNav from '@/components/HeaderNav.vue'
import { RouterView } from 'vue-router'
</script>

<template>
  <div class="main">
<!--    <div class="header">-->
<!--      <HeaderNav />-->
<!--    </div>-->
    <el-scrollbar height="calc(100vh - 104px)">
      <div class="content">
        <RouterView />
      </div>
    </el-scrollbar>
  </div>
</template>

<style>
.main {
  height: 100%;
}

.content {
  position: relative;
  max-width: 100%;
  width: 100%;
  min-height: calc(100vh - 104px);
  min-width: 320px;
  padding: 0 16px;
  box-sizing: border-box;
  border: 1px solid #e4e7ed;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);
}

</style>
