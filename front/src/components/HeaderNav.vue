<script setup>
import { useRouter } from 'vue-router'
import { computed } from 'vue'
import { authState, clearAuthSession, hasAdminRole, isLoggedIn } from '@/utils/auth'

const router = useRouter()
const user = computed(() => authState.user)

const logout = () => {
  clearAuthSession()
  router.push({ name: 'home' })
}

</script>

<template>
  <div class="main">
    <div class="logo" @click="router.push({name: 'home'})">
      <span>题目列表</span>
    </div>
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
            <el-dropdown-item @click="logout">退出登录</el-dropdown-item>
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
   justify-content: space-between;
   padding: 0 16px;
   height: 50px;
   background-color: #fff;
   box-shadow: 0 2px 4px 0 rgba(0, 0, 0, 0.1);
 }
 .logo {
   display: flex;
   align-items: center;
   cursor: pointer;
   font-weight: 700;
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
