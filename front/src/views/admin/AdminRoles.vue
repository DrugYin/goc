<script setup>
import { onMounted, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Delete, Edit, Plus, Refresh, Setting } from '@element-plus/icons-vue'
import { adminApis } from '@/api/admin'

const rows = ref([])
const routes = ref([])
const loading = ref(false)
const roleDialogVisible = ref(false)
const routeDialogVisible = ref(false)
const editingRole = ref(null)
const checkedRouteIds = ref([])
const roleForm = ref({
  code: '',
  name: '',
  description: '',
  adminAccess: false,
  status: 1
})

const loadRoles = async () => {
  loading.value = true
  try {
    const [roleRes, routeRes] = await Promise.all([
      adminApis.getRoles(),
      adminApis.getRoutes()
    ])
    rows.value = roleRes.data || []
    routes.value = routeRes.data || []
  } finally {
    loading.value = false
  }
}

const openCreateDialog = () => {
  editingRole.value = null
  roleForm.value = {
    code: '',
    name: '',
    description: '',
    adminAccess: false,
    status: 1
  }
  roleDialogVisible.value = true
}

const openEditDialog = (row) => {
  editingRole.value = row
  roleForm.value = { ...row }
  roleDialogVisible.value = true
}

const saveRole = async () => {
  try {
    if (editingRole.value) {
      await adminApis.updateRole(roleForm.value)
    } else {
      await adminApis.createRole(roleForm.value)
    }
    ElMessage.success('角色已保存')
    roleDialogVisible.value = false
    await loadRoles()
  } catch {
    // 错误已由 axios 拦截器通过 ElMessage 展示
  }
}

const deleteRole = async (row) => {
  await ElMessageBox.confirm(`确认删除角色 ${row.name}？`, '删除确认', { type: 'warning' })
  try {
    await adminApis.deleteRole(row.id)
    ElMessage.success('角色已删除')
    await loadRoles()
  } catch {
    // 错误已由 axios 拦截器通过 ElMessage 展示
  }
}

const openRouteDialog = async (row) => {
  try {
    editingRole.value = row
    const res = await adminApis.getRoleRoutes(row.id)
    checkedRouteIds.value = res.data || []
    routeDialogVisible.value = true
  } catch {
    // 错误已由 axios 拦截器通过 ElMessage 展示
  }
}

const saveRoleRoutes = async () => {
  try {
    await adminApis.updateRoleRoutes(editingRole.value.id, checkedRouteIds.value)
    ElMessage.success('路由权限已保存')
    routeDialogVisible.value = false
  } catch {
    // 错误已由 axios 拦截器通过 ElMessage 展示
  }
}

onMounted(loadRoles)
</script>

<template>
  <section class="admin-page">
    <div class="page-head">
      <h2>角色管理</h2>
      <div class="actions">
        <el-button :icon="Refresh" @click="loadRoles">刷新</el-button>
        <el-button type="primary" :icon="Plus" @click="openCreateDialog">新增角色</el-button>
      </div>
    </div>
    <el-table v-loading="loading" :data="rows" border>
      <el-table-column prop="id" label="ID" width="80" />
      <el-table-column prop="code" label="编码" />
      <el-table-column prop="name" label="名称" />
      <el-table-column prop="description" label="描述" />
      <el-table-column label="后台访问" width="120">
        <template #default="{ row }">
          <el-tag :type="row.adminAccess ? 'success' : 'info'">{{ row.adminAccess ? '是' : '否' }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="系统角色" width="120">
        <template #default="{ row }">
          <el-tag :type="row.systemRole ? 'warning' : 'info'">{{ row.systemRole ? '是' : '否' }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="状态" width="100">
        <template #default="{ row }">
          <el-tag :type="row.status === 1 ? 'success' : 'info'">{{ row.status === 1 ? '启用' : '停用' }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="260">
        <template #default="{ row }">
          <el-button link type="primary" :icon="Setting" @click="openRouteDialog(row)">路由</el-button>
          <el-button link type="primary" :icon="Edit" @click="openEditDialog(row)">编辑</el-button>
          <el-button link type="danger" :icon="Delete" :disabled="row.systemRole" @click="deleteRole(row)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <el-dialog v-model="roleDialogVisible" :title="editingRole ? '编辑角色' : '新增角色'" width="520px">
      <el-form label-width="90px">
        <el-form-item label="编码">
          <el-input v-model="roleForm.code" :disabled="Boolean(editingRole?.systemRole)" />
        </el-form-item>
        <el-form-item label="名称">
          <el-input v-model="roleForm.name" />
        </el-form-item>
        <el-form-item label="描述">
          <el-input v-model="roleForm.description" />
        </el-form-item>
        <el-form-item label="后台访问">
          <el-switch v-model="roleForm.adminAccess" :disabled="Boolean(editingRole?.systemRole)" />
        </el-form-item>
        <el-form-item label="状态">
          <el-switch
            v-model="roleForm.status"
            :active-value="1"
            :inactive-value="0"
            :disabled="Boolean(editingRole?.systemRole)"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="roleDialogVisible = false">取消</el-button>
        <el-button type="primary" :icon="Edit" @click="saveRole">保存</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="routeDialogVisible" title="路由权限" width="520px">
      <el-checkbox-group v-model="checkedRouteIds" class="route-list">
        <el-checkbox v-for="route in routes" :key="route.id" :label="route.id">
          {{ route.title }}（{{ route.path }}）
        </el-checkbox>
      </el-checkbox-group>
      <template #footer>
        <el-button @click="routeDialogVisible = false">取消</el-button>
        <el-button type="primary" :icon="Setting" @click="saveRoleRoutes">保存</el-button>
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
.route-list {
  display: grid;
  gap: 10px;
}
</style>
