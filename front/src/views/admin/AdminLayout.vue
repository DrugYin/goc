<script setup>
import { computed, onMounted, provide, ref } from 'vue'
import { useRoute, RouterView } from 'vue-router'
import { adminApis } from '@/api/admin'

const route = useRoute()
const routes = ref([])

const activePath = computed(() => route.path)
const visibleRoutes = computed(() => routes.value.filter(item => item.visible))

provide('adminRoutes', routes)

onMounted(async () => {
  try {
    const res = await adminApis.getRoutes()
    routes.value = res.data || []
  } catch {
    // 错误已由 axios 拦截器通过 ElMessage 展示
  }
})
</script>

<template>
  <div class="admin-shell">
    <aside class="admin-sidebar">
      <div class="sidebar-title">GoC Admin</div>
      <el-menu :default-active="activePath" router>
        <el-menu-item
            v-for="item in visibleRoutes"
            :key="item.id"
            :index="item.path"
        >
          <span>{{ item.title }}</span>
        </el-menu-item>
      </el-menu>
    </aside>
    <main class="admin-main">
      <RouterView />
    </main>
  </div>
</template>

<style scoped>
.admin-shell {
  display: grid;
  grid-template-columns: 220px minmax(0, 1fr);
  min-height: calc(100vh - var(--header-height));
  background: #f4f6f8;
}
.admin-sidebar {
  background: #fff;
  border-right: 1px solid #dcdfe6;
}
.sidebar-title {
  height: 56px;
  display: flex;
  align-items: center;
  padding: 0 20px;
  font-weight: 700;
  border-bottom: 1px solid #ebeef5;
}
.admin-main {
  min-width: 0;
  padding: 20px;
}
@media (max-width: 760px) {
  .admin-shell {
    grid-template-columns: 1fr;
  }
  .admin-sidebar {
    border-right: 0;
    border-bottom: 1px solid #dcdfe6;
  }
}
</style>

<style>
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
