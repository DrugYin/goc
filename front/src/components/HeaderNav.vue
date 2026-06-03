<script setup>
import { useRouter } from 'vue-router'
import { computed } from 'vue'
import { Setting, SwitchButton } from '@element-plus/icons-vue'
import { authApis } from '@/api/auth'
import { logoutWithServer } from '@/utils/authFlow'
import { authState, clearAuthSession, getRefreshToken, hasAdminRole, isLoggedIn } from '@/utils/auth'

const router = useRouter()
const user = computed(() => authState.user)

const logout = async () => {
  await logoutWithServer({
    getRefreshToken,
    logoutApi: authApis.logout,
    clearAuthSession,
    navigate: (path) => router.push(path)
  })
}

const goAccountSettings = () => {
  router.push({ name: 'ProfileAccount' })
}

</script>

<template>
  <div class="main">
    <div class="actions">
      <el-button text @click="router.push({ name: 'home' })">题库</el-button>
      <el-button text @click="router.push({ name: 'ContestList' })">比赛</el-button>
      <el-button v-if="isLoggedIn && hasAdminRole" text @click="router.push('/admin')">后台</el-button>
      <el-button v-if="!isLoggedIn" text @click="router.push('/login')">登录</el-button>
      <el-button v-if="!isLoggedIn" type="primary" @click="router.push('/register')">注册</el-button>
      <el-dropdown v-if="isLoggedIn">
        <span class="user-name">{{ user?.nickname || user?.username }}</span>
        <template #dropdown>
          <el-dropdown-menu>
            <el-dropdown-item :icon="Setting" @click="goAccountSettings">账号设置</el-dropdown-item>
            <el-dropdown-item :icon="SwitchButton" @click="logout">退出登录</el-dropdown-item>
          </el-dropdown-menu>
        </template>
      </el-dropdown>
    </div>
  </div>
</template>

<style scoped>
 .main {
   display: flex;
   align-items: center;
   justify-content: flex-end;
   padding: 0 16px;
   height: 50px;
   background-color: #fff;
   box-shadow: 0 2px 4px 0 rgba(0, 0, 0, 0.1);
 }
 .actions {
   display: flex;
   align-items: center;
   gap: 8px;
 }
 .user-name {
   cursor: pointer;
   color: #303133;
 }
</style>
