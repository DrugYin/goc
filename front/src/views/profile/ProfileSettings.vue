<script setup>
import { computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { ArrowRight, Edit, Lock, Message, User } from '@element-plus/icons-vue'
import { authState } from '@/utils/auth'
import { buildAccountSecurityRows, getProfileMenuItems } from '@/utils/accountSettings'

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
const roleText = computed(() => {
  const roles = user.value.roles || []
  return roles.length ? roles.join('、') : '普通用户'
})

const goMenu = (item) => {
  router.push({ name: item.routeName })
}

const showPendingMessage = () => {
  ElMessage.info('账号资料编辑功能暂未开放')
}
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
            <el-button link :icon="Edit" @click="showPendingMessage">编辑</el-button>
          </div>
        </div>

        <div v-else class="info-panel">
          <div class="avatar">{{ displayName.slice(0, 1).toUpperCase() }}</div>
          <div class="info-copy">
            <h2>{{ displayName }}</h2>
            <p>{{ user.username || '暂未设置用户名' }}</p>
          </div>
          <div class="info-grid">
            <div class="info-item">
              <span>账号</span>
              <strong>{{ user.id || user.username || '未设置' }}</strong>
            </div>
            <div class="info-item">
              <span>角色</span>
              <strong>{{ roleText }}</strong>
            </div>
            <div class="info-item">
              <span>密码状态</span>
              <strong>{{ user.forcePasswordChange ? '需修改密码' : '正常' }}</strong>
            </div>
            <button class="account-shortcut" type="button" @click="router.push({ name: 'ProfileAccount' })">
              <span>查看账号安全</span>
              <el-icon><ArrowRight /></el-icon>
            </button>
          </div>
        </div>
      </section>
    </div>
  </div>
</template>

<style scoped>
.profile-page {
  min-height: calc(100vh - 52px);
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
