<script setup>
import { onMounted, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Delete, Edit, Plus, Refresh } from '@element-plus/icons-vue'
import { adminApis } from '@/api/admin'

const routes = ref([])
const components = ref({})
const loading = ref(false)
const dialogVisible = ref(false)
const editingRoute = ref(null)
const routeForm = ref({
  path: '',
  name: '',
  title: '',
  component: 'AdminDashboard',
  icon: '',
  parentId: 0,
  sortOrder: 100,
  visible: true,
  status: 1
})

const loadRoutes = async () => {
  loading.value = true
  try {
    const [routeRes, componentRes] = await Promise.all([
      adminApis.getRoutes(),
      adminApis.getRouteComponents()
    ])
    routes.value = routeRes.data || []
    components.value = componentRes.data || {}
  } finally {
    loading.value = false
  }
}

const openCreateDialog = () => {
  editingRoute.value = null
  routeForm.value = {
    path: '',
    name: '',
    title: '',
    component: 'AdminDashboard',
    icon: '',
    parentId: 0,
    sortOrder: 100,
    visible: true,
    status: 1
  }
  dialogVisible.value = true
}

const openEditDialog = (row) => {
  editingRoute.value = row
  routeForm.value = { ...row }
  dialogVisible.value = true
}

const saveRoute = async () => {
  try {
    if (editingRoute.value) {
      await adminApis.updateRoute(routeForm.value)
    } else {
      await adminApis.createRoute(routeForm.value)
    }
    ElMessage.success('路由已保存')
    dialogVisible.value = false
    await loadRoutes()
  } catch {
    // 错误已由 axios 拦截器通过 ElMessage 展示
  }
}

const deleteRoute = async (row) => {
  await ElMessageBox.confirm(`确认删除路由 ${row.title}？`, '删除确认', { type: 'warning' })
  try {
    await adminApis.deleteRoute(row.id)
    ElMessage.success('路由已删除')
  } catch {
    // 错误已由 axios 拦截器通过 ElMessage 展示
  }
  await loadRoutes()
}

onMounted(loadRoutes)
</script>

<template>
  <section class="admin-page">
    <div class="page-head">
      <h2>路由管理</h2>
      <div class="actions">
        <el-button :icon="Refresh" @click="loadRoutes">刷新</el-button>
        <el-button type="primary" :icon="Plus" @click="openCreateDialog">新增路由</el-button>
      </div>
    </div>
    <el-alert type="info" :closable="false" show-icon>
      路由组件来自前端白名单：{{ Object.keys(components).join(', ') }}
    </el-alert>
    <el-table v-loading="loading" :data="routes" border style="margin-top: 16px;">
      <el-table-column prop="path" label="路径" />
      <el-table-column prop="title" label="菜单标题" />
      <el-table-column prop="component" label="组件" />
      <el-table-column prop="icon" label="图标" />
      <el-table-column prop="sortOrder" label="排序" width="90" />
      <el-table-column label="显示" width="90">
        <template #default="{ row }">
          <el-tag :type="row.visible ? 'success' : 'info'">{{ row.visible ? '显示' : '隐藏' }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="状态" width="90">
        <template #default="{ row }">
          <el-tag :type="row.status === 1 ? 'success' : 'info'">{{ row.status === 1 ? '启用' : '停用' }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="160">
        <template #default="{ row }">
          <el-button link type="primary" :icon="Edit" @click="openEditDialog(row)">编辑</el-button>
          <el-button link type="danger" :icon="Delete" @click="deleteRoute(row)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <el-dialog v-model="dialogVisible" :title="editingRoute ? '编辑路由' : '新增路由'" width="560px">
      <el-form label-width="90px">
        <el-form-item label="路径">
          <el-input v-model="routeForm.path" placeholder="/admin/example" />
        </el-form-item>
        <el-form-item label="名称">
          <el-input v-model="routeForm.name" placeholder="AdminExample" />
        </el-form-item>
        <el-form-item label="菜单标题">
          <el-input v-model="routeForm.title" />
        </el-form-item>
        <el-form-item label="组件">
          <el-select v-model="routeForm.component" style="width: 100%;">
            <el-option
              v-for="(label, key) in components"
              :key="key"
              :label="`${label}（${key}）`"
              :value="key"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="图标">
          <el-input v-model="routeForm.icon" />
        </el-form-item>
        <el-form-item label="排序">
          <el-input-number v-model="routeForm.sortOrder" :min="0" />
        </el-form-item>
        <el-form-item label="显示">
          <el-switch v-model="routeForm.visible" />
        </el-form-item>
        <el-form-item label="状态">
          <el-switch v-model="routeForm.status" :active-value="1" :inactive-value="0" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :icon="Edit" @click="saveRoute">保存</el-button>
      </template>
    </el-dialog>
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
.actions {
  display: flex;
  gap: 10px;
}
</style>
