<script setup>
import { computed, onMounted, reactive, ref, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { ArrowRight, Edit, Lock, Message, User } from '@element-plus/icons-vue'
import { authApis } from '@/api/auth'
import { authState, getRefreshToken, setCurrentUser } from '@/utils/auth'
import {
  buildAccountSecurityRows,
  buildPasswordForm,
  buildProfileForm,
  getProfileMenuItems,
  mergeProfileUser,
  validatePasswordForm
} from '@/utils/accountSettings'

const route = useRoute()
const router = useRouter()

const iconMap = {
  User,
  Lock,
  Message
}

const menuItems = getProfileMenuItems()
const user = computed(() => authState.user || {})
const activeRouteName = computed(() => route.name)
const displayName = computed(() => user.value.nickname || user.value.username || 'GoC 用户')
const accountRows = computed(() => buildAccountSecurityRows(user.value))
const editingProfile = ref(false)
const savingProfile = ref(false)
const passwordDialogVisible = ref(false)
const savingPassword = ref(false)
const profileForm = reactive(buildProfileForm(user.value))
const passwordForm = reactive(buildPasswordForm())

const goMenu = (item) => {
  router.push({ name: item.routeName })
}

const resetProfileForm = () => {
  Object.assign(profileForm, buildProfileForm(user.value))
}

watch(user, resetProfileForm, { immediate: true })

const startProfileEdit = () => {
  resetProfileForm()
  editingProfile.value = true
}

const cancelProfileEdit = () => {
  resetProfileForm()
  editingProfile.value = false
}

const resetPasswordForm = () => {
  Object.assign(passwordForm, buildPasswordForm())
}

const openPasswordDialog = () => {
  resetPasswordForm()
  passwordDialogVisible.value = true
}

const saveProfile = async () => {
  savingProfile.value = true
  try {
    const res = await authApis.updateProfile({
      nickname: profileForm.nickname,
      email: profileForm.email
    })
    setCurrentUser(mergeProfileUser(user.value, res.data))
    editingProfile.value = false
    ElMessage.success('个人资料已更新')
  } catch {
    // 错误已由 axios 拦截器通过 ElMessage 展示
  } finally {
    savingProfile.value = false
  }
}

const savePassword = async () => {
  const validation = validatePasswordForm(passwordForm)
  if (!validation.valid) {
    ElMessage.warning(validation.message)
    return
  }
  const refreshToken = getRefreshToken()
  if (!refreshToken) {
    ElMessage.error('登录状态已过期，请重新登录')
    return
  }

  savingPassword.value = true
  try {
    const res = await authApis.changePassword({
      currentPassword: passwordForm.currentPassword,
      newPassword: passwordForm.newPassword,
      refreshToken
    })
    setCurrentUser(mergeProfileUser(user.value, res.data))
    passwordDialogVisible.value = false
    resetPasswordForm()
    ElMessage.success('密码已更新')
  } catch {
    // 错误已由 axios 拦截器通过 ElMessage 展示
  } finally {
    savingPassword.value = false
  }
}

const loadCurrentProfile = async () => {
  try {
    const res = await authApis.me()
    setCurrentUser(mergeProfileUser(user.value, res.data))
  } catch {
    // 错误已由 axios 拦截器通过 ElMessage 展示
  }
}

const editAccountRow = (row) => {
  if (row.key === 'email') {
    router.push({ name: 'ProfileInfo' })
    startProfileEdit()
    return
  }
  if (row.key === 'password') {
    openPasswordDialog()
    return
  }
  ElMessage.info('账号暂不支持修改')
}

onMounted(loadCurrentProfile)
</script>

<template>
  <div class="profile-page">
    <div class="profile-shell">
      <aside class="profile-sidebar">
        <button
          v-for="item in menuItems"
          :key="item.routeName"
          class="profile-menu-item"
          :class="{ active: activeRouteName === item.routeName }"
          type="button"
          @click="goMenu(item)"
        >
          <el-icon>
            <component :is="iconMap[item.icon]" />
          </el-icon>
          <span>{{ item.label }}</span>
        </button>
      </aside>

      <section class="profile-card">
        <header class="profile-card-head">
          <h1>{{ activeRouteName === 'ProfileAccount' ? '账号安全' : '个人资料' }}</h1>
        </header>

        <div v-if="activeRouteName === 'ProfileAccount'" class="account-list">
          <div v-for="row in accountRows" :key="row.key" class="account-row">
            <div class="row-label">
              <el-icon>
                <component :is="iconMap[row.icon]" />
              </el-icon>
              <span>{{ row.label }}</span>
            </div>
            <strong>{{ row.value }}</strong>
            <el-button link :icon="Edit" @click="editAccountRow(row)">编辑</el-button>
          </div>
        </div>

        <div v-else class="info-panel">
          <div class="avatar">{{ displayName.slice(0, 1).toUpperCase() }}</div>
          <div class="info-copy">
            <h2>{{ displayName }}</h2>
            <p>{{ user.username || '暂未设置用户名' }}</p>
          </div>
          <el-form v-if="editingProfile" class="profile-form" label-position="top" @submit.prevent>
            <el-form-item label="账号">
              <el-input v-model="profileForm.username" size="large" disabled />
            </el-form-item>
            <el-form-item label="昵称">
              <el-input v-model="profileForm.nickname" size="large" maxlength="50" show-word-limit />
            </el-form-item>
            <el-form-item label="电子邮箱">
              <el-input v-model="profileForm.email" size="large" maxlength="100" placeholder="未绑定" />
            </el-form-item>
            <div class="form-actions">
              <el-button @click="cancelProfileEdit">取消</el-button>
              <el-button type="primary" :loading="savingProfile" @click="saveProfile">保存</el-button>
            </div>
          </el-form>
          <div v-else class="info-grid">
            <div class="info-item">
              <span>账号</span>
              <strong>{{ user.username || '未设置' }}</strong>
            </div>
            <div class="info-item">
              <span>电子邮箱</span>
              <strong>{{ user.email || '未绑定' }}</strong>
            </div>
            <div class="info-item">
              <span>密码状态</span>
              <strong>{{ user.forcePasswordChange ? '需修改密码' : '正常' }}</strong>
            </div>
            <button class="account-shortcut" type="button" @click="startProfileEdit">
              <span>修改个人资料</span>
              <el-icon><Edit /></el-icon>
            </button>
            <button class="account-shortcut" type="button" @click="router.push({ name: 'ProfileAccount' })">
              <span>查看账号安全</span>
              <el-icon><ArrowRight /></el-icon>
            </button>
          </div>
        </div>
      </section>
    </div>

    <el-dialog
      v-model="passwordDialogVisible"
      title="修改密码"
      width="440px"
      @closed="resetPasswordForm"
    >
      <el-form class="password-form" label-position="top" @submit.prevent>
        <el-form-item label="当前密码">
          <el-input
            v-model="passwordForm.currentPassword"
            type="password"
            autocomplete="current-password"
            show-password
          />
        </el-form-item>
        <el-form-item label="新密码">
          <el-input
            v-model="passwordForm.newPassword"
            type="password"
            autocomplete="new-password"
            show-password
          />
        </el-form-item>
        <el-form-item label="确认新密码">
          <el-input
            v-model="passwordForm.confirmPassword"
            type="password"
            autocomplete="new-password"
            show-password
          />
        </el-form-item>
        <p class="password-tip">新密码需为8-64位，并至少包含字母和数字。</p>
      </el-form>
      <template #footer>
        <el-button @click="passwordDialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="savingPassword" @click="savePassword">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<style scoped>
.profile-page {
  min-height: calc(100vh - var(--header-height));
  background: #f5f7fa;
  padding: 32px 24px;
  box-sizing: border-box;
}

.profile-shell {
  width: min(1160px, 100%);
  margin: 0 auto;
  display: grid;
  grid-template-columns: 260px minmax(0, 1fr);
  gap: 20px;
}

.profile-sidebar,
.profile-card {
  background: #fff;
  border: 1px solid #ebeef5;
  border-radius: 8px;
  box-shadow: 0 4px 16px rgba(31, 45, 61, 0.06);
}

.profile-sidebar {
  height: max-content;
  padding: 16px;
}

.profile-menu-item {
  width: 100%;
  height: 46px;
  border: 0;
  border-radius: 6px;
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 0 14px;
  margin: 6px 0;
  background: transparent;
  color: #606266;
  font-size: 15px;
  cursor: pointer;
  text-align: left;
  transition: color 0.2s ease, background 0.2s ease;
}

.profile-menu-item .el-icon {
  font-size: 20px;
}

.profile-menu-item.active {
  color: #18a058;
  background: #e8f7ef;
  font-weight: 600;
}

.profile-card {
  min-height: 360px;
}

.profile-card-head {
  height: 62px;
  display: flex;
  align-items: center;
  padding: 0 24px;
  border-bottom: 1px solid #ebeef5;
}

.profile-card-head h1 {
  margin: 0;
  font-size: 18px;
  font-weight: 600;
  color: #303133;
}

.account-list {
  padding: 22px 24px 16px;
}

.account-row {
  min-height: 76px;
  display: grid;
  grid-template-columns: 180px minmax(0, 1fr) auto;
  align-items: center;
  gap: 18px;
  border-bottom: 1px solid #ebeef5;
}

.account-row:last-child {
  border-bottom: 0;
}

.row-label {
  display: flex;
  align-items: center;
  gap: 10px;
  color: #606266;
}

.row-label .el-icon {
  color: #303133;
  font-size: 18px;
}

.account-row strong {
  color: #303133;
  font-size: 15px;
  font-weight: 600;
  overflow-wrap: anywhere;
}

.info-panel {
  padding: 36px 28px;
}

.avatar {
  width: 86px;
  height: 86px;
  margin: 0 auto 14px;
  border-radius: 50%;
  display: grid;
  place-items: center;
  color: #18a058;
  background: #e8f7ef;
  border: 1px solid #b7ebcb;
  font-size: 34px;
  font-weight: 700;
}

.info-copy {
  text-align: center;
  margin-bottom: 28px;
}

.info-copy h2 {
  margin: 0 0 6px;
  font-size: 22px;
  color: #303133;
}

.info-copy p {
  margin: 0;
  color: #909399;
}

.info-grid {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 14px;
}

.profile-form {
  width: min(560px, 100%);
  margin: 0 auto;
}

.password-form {
  margin-top: 4px;
}

.password-tip {
  margin: -2px 0 0;
  color: #909399;
  font-size: 13px;
}

.form-actions {
  display: flex;
  justify-content: flex-end;
  gap: 10px;
}

.info-item,
.account-shortcut {
  min-height: 72px;
  border: 1px solid #ebeef5;
  border-radius: 6px;
  padding: 14px 16px;
  background: #fff;
  box-sizing: border-box;
}

.info-item span {
  display: block;
  margin-bottom: 8px;
  color: #909399;
  font-size: 13px;
}

.info-item strong {
  color: #303133;
  font-size: 15px;
}

.account-shortcut {
  display: flex;
  align-items: center;
  justify-content: space-between;
  color: #18a058;
  border-color: #b7ebcb;
  background: #f3fbf6;
  font-size: 15px;
  cursor: pointer;
}

@media (max-width: 760px) {
  .profile-page {
    padding: 16px;
  }

  .profile-shell {
    grid-template-columns: 1fr;
  }

  .profile-sidebar {
    display: grid;
    grid-template-columns: repeat(2, minmax(0, 1fr));
    gap: 8px;
  }

  .profile-menu-item {
    margin: 0;
    justify-content: center;
  }

  .account-row {
    grid-template-columns: 1fr;
    gap: 8px;
    padding: 16px 0;
  }

  .account-row .el-button {
    justify-self: start;
  }

  .info-grid {
    grid-template-columns: 1fr;
  }
}
</style>
