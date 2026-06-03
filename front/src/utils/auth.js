import { reactive, computed } from 'vue'

const ACCESS_TOKEN_KEY = 'goc_access_token'
const REFRESH_TOKEN_KEY = 'goc_refresh_token'
const USER_KEY = 'goc_current_user'

const readUser = () => {
  const value = localStorage.getItem(USER_KEY)
  if (!value) return null
  try {
    return JSON.parse(value)
  } catch {
    return null
  }
}

export const authState = reactive({
  token: localStorage.getItem(ACCESS_TOKEN_KEY),
  user: readUser(),
})

export const getAccessToken = () => authState.token

export const getRefreshToken = () => localStorage.getItem(REFRESH_TOKEN_KEY)

export const getCurrentUser = () => authState.user

export const setAuthSession = ({ accessToken, refreshToken, user }) => {
  localStorage.setItem(ACCESS_TOKEN_KEY, accessToken)
  localStorage.setItem(REFRESH_TOKEN_KEY, refreshToken)
  localStorage.setItem(USER_KEY, JSON.stringify(user))
  authState.token = accessToken
  authState.user = user
}

export const setAccessToken = (token) => {
  localStorage.setItem(ACCESS_TOKEN_KEY, token)
  authState.token = token
}

export const setCurrentUser = (user) => {
  localStorage.setItem(USER_KEY, JSON.stringify(user))
  authState.user = user
}

export const clearAuthSession = () => {
  localStorage.removeItem(ACCESS_TOKEN_KEY)
  localStorage.removeItem(REFRESH_TOKEN_KEY)
  localStorage.removeItem(USER_KEY)
  authState.token = null
  authState.user = null
}

export const isLoggedIn = computed(() => Boolean(authState.token))

export const hasAdminRole = computed(() => Boolean(authState.user?.roles?.includes('SUPER_ADMIN')))
