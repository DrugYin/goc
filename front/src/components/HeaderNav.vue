<script setup>
import { useRoute, useRouter } from 'vue-router'
import { computed } from 'vue'
import {
  Histogram,
  House,
  Setting,
  SwitchButton,
  Tickets,
  Trophy
} from '@element-plus/icons-vue'
import { authApis } from '@/api/auth'
import { logoutWithServer } from '@/utils/authFlow'
import { authState, clearAuthSession, getRefreshToken, hasAdminRole, isLoggedIn } from '@/utils/auth'

const router = useRouter()
const route = useRoute()
const user = computed(() => authState.user)

const navItems = computed(() => [
  { key: 'home', label: '首页', routeName: 'home', activeRoutes: ['home'], icon: House },
  { key: 'problems', label: '题库', routeName: 'ProblemList', activeRoutes: ['ProblemList', 'ProblemPractice'], icon: Tickets },
  { key: 'contests', label: '竞赛', routeName: 'ContestList', activeRoutes: ['ContestList', 'ContestDetail', 'ContestPractice', 'ContestPublicRanking'], icon: Trophy },
  { key: 'ranking', label: '排行榜', routeName: 'RankingPage', activeRoutes: ['RankingPage'], icon: Histogram }
])

const isActiveNav = (item) => item.activeRoutes.includes(route.name)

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
  <header class="site-header">
    <button class="brand" type="button" @click="router.push({ name: 'home' })">
      <img src="@/assets/logo.png" alt="GoC" />
      <span>CREATIVE</span>
    </button>

    <nav class="nav-links" aria-label="主导航">
      <button
        v-for="item in navItems"
        :key="item.key"
        class="nav-link"
        :class="{ active: isActiveNav(item) }"
        type="button"
        @click="router.push({ name: item.routeName })"
      >
        <el-icon><component :is="item.icon" /></el-icon>
        <span>{{ item.label }}</span>
      </button>
    </nav>

    <div class="actions">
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
  </header>
</template>

<style scoped>
.site-header {
  position: sticky;
  top: 0;
  z-index: 20;
  display: grid;
  grid-template-columns: 230px minmax(0, 1fr) 230px;
  align-items: center;
  gap: 20px;
  height: 62px;
  padding: 0 clamp(14px, 4vw, 84px);
  border-bottom: 1px solid #e5e7eb;
  background: rgba(255, 255, 255, 0.94);
  box-shadow: 0 2px 12px rgba(15, 23, 42, 0.06);
  box-sizing: border-box;
  backdrop-filter: blur(12px);
}

.brand {
  display: inline-flex;
  align-items: center;
  gap: 9px;
  width: fit-content;
  border: 0;
  background: transparent;
  color: #20252b;
  font-size: 18px;
  font-weight: 800;
  letter-spacing: 0.02em;
  cursor: pointer;
}

.brand img {
  width: 42px;
  height: 42px;
  object-fit: contain;
}

.nav-links {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: clamp(8px, 2vw, 30px);
  min-width: 0;
}

.nav-link {
  display: inline-flex;
  align-items: center;
  gap: 6px;
  min-height: 40px;
  border: 0;
  background: transparent;
  color: #343942;
  font-size: 16px;
  font-weight: 700;
  cursor: pointer;
  transition: color 0.18s ease, transform 0.18s ease;
}

.nav-link:hover,
.nav-link.active {
  color: #18a05f;
}

.nav-link:hover {
  transform: translateY(-1px);
}

.actions {
  display: flex;
  align-items: center;
  justify-content: flex-end;
  gap: 8px;
  min-width: 0;
}

.user-name {
  cursor: pointer;
  color: #303133;
  font-weight: 700;
}

@media (max-width: 1020px) {
  .site-header {
    grid-template-columns: auto 1fr auto;
    padding: 0 14px;
  }

  .brand span {
    display: none;
  }

  .nav-links {
    justify-content: flex-start;
    overflow-x: auto;
  }

  .nav-link {
    white-space: nowrap;
  }
}

@media (max-width: 720px) {
  .site-header {
    grid-template-columns: auto 1fr;
    height: auto;
    min-height: 62px;
    padding: 8px 12px;
  }

  .nav-links {
    grid-column: 1 / -1;
    order: 3;
    padding-bottom: 2px;
  }

  .actions {
    justify-content: flex-end;
  }
}
</style>
