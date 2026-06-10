<template>
  <div class="forbidden">
    <h1>403</h1>
    <p>当前账号没有访问该页面的权限。</p>
    <el-button type="primary" @click="$router.push('/home')">返回题库</el-button>
  </div>
</template>

<style scoped>
.forbidden {
  min-height: calc(100vh - var(--header-height));
  display: grid;
  place-items: center;
  align-content: center;
  gap: 12px;
  color: #303133;
}
.forbidden h1 {
  margin: 0;
  font-size: 56px;
}
</style>
