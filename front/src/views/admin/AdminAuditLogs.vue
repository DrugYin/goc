<script setup>
import { onMounted, ref } from 'vue'
import { adminApis } from '@/api/admin'

const rows = ref([])
const loading = ref(false)

const loadLogs = async () => {
  loading.value = true
  try {
    const res = await adminApis.getAuditLogs()
    rows.value = res.data || []
  } finally {
    loading.value = false
  }
}

onMounted(loadLogs)
</script>

<template>
  <section class="admin-page">
    <div class="page-head">
      <h2>审计日志</h2>
      <el-button @click="loadLogs">刷新</el-button>
    </div>
    <el-table v-loading="loading" :data="rows" border>
      <el-table-column prop="id" label="ID" width="80" />
      <el-table-column prop="actorUserId" label="操作人" width="100" />
      <el-table-column prop="action" label="操作" width="140" />
      <el-table-column prop="targetType" label="目标类型" width="120" />
      <el-table-column prop="targetId" label="目标ID" width="120" />
      <el-table-column prop="detail" label="详情" />
      <el-table-column prop="gmtCreate" label="时间" width="180" />
    </el-table>
  </section>
</template>

<style scoped>
.page-head {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 16px;
}
.page-head h2 {
  margin: 0;
}
</style>
