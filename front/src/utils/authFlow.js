const applyRefreshedSession = (session, originalRequest, setAuthSession) => {
  setAuthSession(session)
  originalRequest.headers = originalRequest.headers || {}
  originalRequest.headers.Authorization = `Bearer ${session.accessToken}`
  return originalRequest
}

const logoutWithServer = async ({
  getRefreshToken,
  logoutApi,
  clearAuthSession,
  navigate
}) => {
  const refreshToken = getRefreshToken()
  try {
    if (refreshToken) {
      await logoutApi(refreshToken)
    }
  } catch {
    // 本地态必须清掉；服务端不可达时不能把用户困在已失效会话里。
  } finally {
    clearAuthSession()
    navigate('/home')
  }
}

module.exports = {
  applyRefreshedSession,
  logoutWithServer
}
