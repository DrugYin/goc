<script setup>
import { onMounted, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { adminApis } from '@/api/admin'

const rows = ref([])
const loading = ref(false)

const loadConfigs = async () => {
  loading.value = true
  try {
    const res = await adminApis.getConfigs()
    rows.value = res.data || []
  } finally {
    loading.value = false
  }
}

const saveConfig = async (row) => {
  try {
    await adminApis.updateConfig(row)
    ElMessage.success('配置已保存')
  } catch {
    // 错误已由 axios 拦截器通过 ElMessage 展示
  }
}

onMounted(loadConfigs)
</script>

<template>
  <section class="admin-page">
    <div class="page-head">
      <h2>项目配置</h2>
      <el-button @click="loadConfigs">刷新</el-button>
    </div>
    <el-table v-loading="loading" :data="rows" border>
      <el-table-column prop="configKey" label="配置键" width="220" />
      <el-table-column label="配置值">
        <template #default="{ row }">
          <el-input v-model="row.configValue" />
        </template>
      </el-table-column>
      <el-table-column prop="description" label="描述" />
      <el-table-column label="操作" width="100">
        <template #default="{ row }">
          <el-button link type="primary" @click="saveConfig(row)">保存</el-button>
        </template>
      </el-table-column>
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
