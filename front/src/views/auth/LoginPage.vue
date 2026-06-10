<script setup>
import { reactive, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { authApis } from '@/api/auth'
import { setAuthSession } from '@/utils/auth'

const router = useRouter()
const route = useRoute()
const loading = ref(false)
const form = reactive({
  username: '',
  password: ''
})

const login = async () => {
  loading.value = true
  try {
    const res = await authApis.login(form)
    setAuthSession(res.data)
    ElMessage.success('登录成功')
    router.push(route.query.redirect || '/home')
  } catch {
    // 错误已由 axios 拦截器通过 ElMessage 展示
  } finally {
    loading.value = false
  }
}
</script>

<template>
  <div class="auth-page">
    <section class="auth-panel">
      <h1>登录 GoC</h1>
      <el-form label-position="top" @submit.prevent>
        <el-form-item label="用户名">
          <el-input v-model="form.username" size="large" autocomplete="username" />
        </el-form-item>
        <el-form-item label="密码">
          <el-input v-model="form.password" type="password" size="large" autocomplete="current-password" show-password />
        </el-form-item>
        <el-button type="primary" size="large" :loading="loading" @click="login">登录</el-button>
        <el-button link @click="router.push('/register')">没有账号，去注册</el-button>
      </el-form>
    </section>
  </div>
</template>

<style scoped>
.auth-page {
  min-height: calc(100vh - var(--header-height));
  display: grid;
  place-items: center;
  background: #f5f7fa;
}
.auth-panel {
  width: min(420px, calc(100vw - 32px));
  padding: 28px;
  background: #fff;
  border: 1px solid #dcdfe6;
  border-radius: 6px;
}
.auth-panel h1 {
  margin: 0 0 24px;
  font-size: 24px;
}
.el-button {
  width: 100%;
  margin: 8px 0 0;
}
</style>
