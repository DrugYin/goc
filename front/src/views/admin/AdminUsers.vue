<script setup>
import { onMounted, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Edit, Key, Refresh, UserFilled } from '@element-plus/icons-vue'
import { adminApis } from '@/api/admin'

const rows = ref([])
const roles = ref([])
const loading = ref(false)
const roleDialogVisible = ref(false)
const passwordDialogVisible = ref(false)
const activeUser = ref(null)
const selectedRoleIds = ref([])
const resetPassword = ref('')

const loadUsers = async () => {
  loading.value = true
  try {
    const [userRes, roleRes] = await Promise.all([
      adminApis.getUsers(),
      adminApis.getRoles()
    ])
    roles.value = roleRes.data || []
    rows.value = userRes.data.data || []
  } finally {
    loading.value = false
  }
}

const updateStatus = async (row) => {
  try {
    await adminApis.updateUserStatus(row.id, row.status)
    ElMessage.success('状态已更新')
  } catch {
    // 错误已由 axios 拦截器通过 ElMessage 展示
  } finally {
    await loadUsers()
  }
}

const openRoleDialog = (row) => {
  activeUser.value = row
  selectedRoleIds.value = roles.value
    .filter(role => row.roles?.includes(role.code))
    .map(role => role.id)
  roleDialogVisible.value = true
}

const saveRoles = async () => {
  try {
    await adminApis.updateUserRoles(activeUser.value.id, selectedRoleIds.value)
    ElMessage.success('角色已更新')
    roleDialogVisible.value = false
    await loadUsers()
  } catch {
    // 错误已由 axios 拦截器通过 ElMessage 展示
  }
}

const openPasswordDialog = (row) => {
  activeUser.value = row
  resetPassword.value = ''
  passwordDialogVisible.value = true
}

const savePassword = async () => {
  try {
    await adminApis.resetUserPassword(activeUser.value.id, resetPassword.value)
    ElMessage.success('密码已重置')
    passwordDialogVisible.value = false
  } catch {
    // 错误已由 axios 拦截器通过 ElMessage 展示
  }
}

const deleteUser = async (row) => {
  await ElMessageBox.confirm(`确认删除用户 ${row.username}？`, '删除确认', { type: 'warning' })
  try {
    await adminApis.deleteUser(row.id)
    ElMessage.success('用户已删除')
  } catch {
    // 错误已由 axios 拦截器通过 ElMessage 展示
  } finally {
    await loadUsers()
  }
}

onMounted(loadUsers)
</script>

<template>
  <section class="admin-page">
    <div class="page-head">
      <h2>用户管理</h2>
      <el-button :icon="Refresh" @click="loadUsers">刷新</el-button>
    </div>
    <el-table v-loading="loading" :data="rows" border>
      <el-table-column prop="id" label="ID" width="80" />
      <el-table-column prop="username" label="用户名" />
      <el-table-column prop="nickname" label="昵称" />
      <el-table-column label="角色">
        <template #default="{ row }">{{ row.roles?.join(', ') }}</template>
      </el-table-column>
      <el-table-column label="状态" width="120">
        <template #default="{ row }">
          <el-switch
            v-model="row.status"
            :active-value="1"
            :inactive-value="0"
            @change="updateStatus(row)"
          />
        </template>
      </el-table-column>
      <el-table-column label="操作" width="260">
        <template #default="{ row }">
          <el-button link type="primary" :icon="UserFilled" @click="openRoleDialog(row)">角色</el-button>
          <el-button link type="primary" :icon="Key" @click="openPasswordDialog(row)">密码</el-button>
          <el-button link type="danger" @click="deleteUser(row)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <el-dialog v-model="roleDialogVisible" title="分配角色" width="420px">
      <el-checkbox-group v-model="selectedRoleIds" class="role-list">
        <el-checkbox v-for="role in roles" :key="role.id" :label="role.id">
          {{ role.name }}（{{ role.code }}）
        </el-checkbox>
      </el-checkbox-group>
      <template #footer>
        <el-button @click="roleDialogVisible = false">取消</el-button>
        <el-button type="primary" :icon="Edit" @click="saveRoles">保存</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="passwordDialogVisible" title="重置密码" width="420px">
      <el-input v-model="resetPassword" type="password" show-password autocomplete="new-password" />
      <template #footer>
        <el-button @click="passwordDialogVisible = false">取消</el-button>
        <el-button type="primary" :icon="Key" @click="savePassword">保存</el-button>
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
.role-list {
  display: grid;
  gap: 10px;
}
</style>
