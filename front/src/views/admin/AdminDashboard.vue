<template>
  <section class="admin-page">
    <h2>后台首页</h2>
    <el-row :gutter="16">
      <el-col :span="8">
        <div class="metric">
          <span>认证模式</span>
          <strong>JWT 双 Token</strong>
        </div>
      </el-col>
      <el-col :span="8">
        <div class="metric">
          <span>权限模型</span>
          <strong>角色 + 动态菜单</strong>
        </div>
      </el-col>
      <el-col :span="8">
        <div class="metric">
          <span>题库访问</span>
          <strong>公开</strong>
        </div>
      </el-col>
    </el-row>
  </section>
</template>

<style scoped>
.admin-page h2 {
  margin: 0 0 16px;
}
.metric {
  display: flex;
  flex-direction: column;
  gap: 8px;
  padding: 18px;
  background: #fff;
  border: 1px solid #dcdfe6;
  border-radius: 6px;
}
.metric span {
  color: #606266;
}
.metric strong {
  font-size: 20px;
}
</style>
