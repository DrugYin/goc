<script setup>
import { reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { authApis } from '@/api/auth'

const router = useRouter()
const loading = ref(false)
const form = reactive({
  username: '',
  password: '',
  nickname: '',
  email: ''
})

const register = async () => {
  loading.value = true
  try {
    await authApis.register(form)
    ElMessage.success('注册成功，请登录')
    router.push('/login')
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
      <h1>注册账号</h1>
      <el-form label-position="top" @submit.prevent>
        <el-form-item label="用户名">
          <el-input v-model="form.username" size="large" />
        </el-form-item>
        <el-form-item label="密码">
          <el-input v-model="form.password" type="password" size="large" show-password />
        </el-form-item>
        <el-form-item label="昵称">
          <el-input v-model="form.nickname" size="large" />
        </el-form-item>
        <el-form-item label="邮箱">
          <el-input v-model="form.email" size="large" />
        </el-form-item>
        <el-button type="primary" size="large" :loading="loading" @click="register">注册</el-button>
        <el-button link @click="router.push('/login')">已有账号，去登录</el-button>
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
  width: min(460px, calc(100vw - 32px));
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
