const assert = require('assert')
const {
  buildProfileForm,
  buildAccountSecurityRows,
  mergeProfileUser,
  getProfileMenuItems
} = require('../src/utils/accountSettings')

const rows = buildAccountSecurityRows({
  id: 23235137,
  username: 'creative-user',
  email: '18858849426@163.com'
})

assert.deepStrictEqual(rows.map((item) => item.label), ['账号', '电子邮箱', '密码'])
assert.deepStrictEqual(rows.map((item) => item.value), ['creative-user', '18858849426@163.com', '********'])

const fallbackRows = buildAccountSecurityRows({
  username: 'creative-user'
})

assert.strictEqual(fallbackRows[0].value, 'creative-user')
assert.strictEqual(fallbackRows[1].value, '未绑定')

assert.deepStrictEqual(buildProfileForm({
  username: 'creative-user',
  nickname: '  创意用户  ',
  email: '  creative@example.com  '
}), {
  username: 'creative-user',
  nickname: '创意用户',
  email: 'creative@example.com'
})

assert.deepStrictEqual(mergeProfileUser({
  id: 23235137,
  username: 'creative-user',
  nickname: '旧昵称',
  roles: ['USER']
}, {
  username: 'creative-user',
  nickname: '新昵称',
  email: 'new@example.com'
}), {
  id: 23235137,
  username: 'creative-user',
  nickname: '新昵称',
  email: 'new@example.com',
  roles: ['USER']
})

assert.deepStrictEqual(getProfileMenuItems().map((item) => item.routeName), [
  'ProfileInfo',
  'ProfileAccount'
])
