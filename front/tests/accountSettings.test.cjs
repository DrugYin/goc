const assert = require('assert')
const {
  buildPasswordForm,
  buildProfileForm,
  buildAccountSecurityRows,
  mergeProfileUser,
  getProfileMenuItems,
  validatePasswordForm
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
  forcePasswordChange: true,
  roles: ['USER']
}, {
  username: 'creative-user',
  nickname: '新昵称',
  email: 'new@example.com',
  forcePasswordChange: false
}), {
  id: 23235137,
  username: 'creative-user',
  nickname: '新昵称',
  email: 'new@example.com',
  forcePasswordChange: false,
  roles: ['USER']
})

assert.deepStrictEqual(buildPasswordForm(), {
  currentPassword: '',
  newPassword: '',
  confirmPassword: ''
})

assert.deepStrictEqual(validatePasswordForm({
  currentPassword: '',
  newPassword: 'Changed12345',
  confirmPassword: 'Changed12345'
}), {
  valid: false,
  message: '请输入当前密码'
})

assert.deepStrictEqual(validatePasswordForm({
  currentPassword: 'Password12345',
  newPassword: 'weak',
  confirmPassword: 'weak'
}), {
  valid: false,
  message: '新密码需为8-64位并包含字母和数字'
})

assert.deepStrictEqual(validatePasswordForm({
  currentPassword: 'Password12345',
  newPassword: 'Changed12345',
  confirmPassword: 'Changed54321'
}), {
  valid: false,
  message: '两次输入的新密码不一致'
})

assert.deepStrictEqual(validatePasswordForm({
  currentPassword: 'Password12345',
  newPassword: 'Changed12345',
  confirmPassword: 'Changed12345'
}), {
  valid: true,
  message: ''
})

assert.deepStrictEqual(getProfileMenuItems().map((item) => item.routeName), [
  'ProfileInfo',
  'ProfileAccount'
])
