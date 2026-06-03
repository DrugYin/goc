const assert = require('assert')
const {
  applyRefreshedSession,
  logoutWithServer
} = require('../src/utils/authFlow')

const refreshedSession = {
  accessToken: 'new-access-token',
  refreshToken: 'new-refresh-token',
  user: {
    id: 1,
    username: 'admin',
    nickname: '管理员',
    roles: ['SUPER_ADMIN']
  }
}

const originalRequest = {
  headers: {}
}
let savedSession = null

applyRefreshedSession(refreshedSession, originalRequest, (session) => {
  savedSession = session
})

assert.deepStrictEqual(savedSession, refreshedSession)
assert.strictEqual(originalRequest.headers.Authorization, 'Bearer new-access-token')

const runLogoutTests = async () => {
  const events = []
  await logoutWithServer({
    getRefreshToken: () => 'new-refresh-token',
    logoutApi: async (refreshToken) => {
      events.push(`api:${refreshToken}`)
    },
    clearAuthSession: () => events.push('clear'),
    navigate: (path) => events.push(`navigate:${path}`)
  })

  assert.deepStrictEqual(events, [
    'api:new-refresh-token',
    'clear',
    'navigate:/home'
  ])

  const failureEvents = []
  await logoutWithServer({
    getRefreshToken: () => 'expired-refresh-token',
    logoutApi: async (refreshToken) => {
      failureEvents.push(`api:${refreshToken}`)
      throw new Error('network down')
    },
    clearAuthSession: () => failureEvents.push('clear'),
    navigate: (path) => failureEvents.push(`navigate:${path}`)
  })

  assert.deepStrictEqual(failureEvents, [
    'api:expired-refresh-token',
    'clear',
    'navigate:/home'
  ])
}

runLogoutTests()
