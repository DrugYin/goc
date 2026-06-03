const assert = require('assert')
const {
  buildAccountSecurityRows,
  getProfileMenuItems
} = require('../src/utils/accountSettings')

const rows = buildAccountSecurityRows({
  id: 23235137,
  username: 'creative-user',
  email: '18858849426@163.com'
})

assert.deepStrictEqual(rows.map((item) => item.label), ['账号', '电子邮箱', '密码'])
assert.deepStrictEqual(rows.map((item) => item.value), ['23235137', '18858849426@163.com', '********'])

const fallbackRows = buildAccountSecurityRows({
  username: 'creative-user'
})

assert.strictEqual(fallbackRows[0].value, 'creative-user')
assert.strictEqual(fallbackRows[1].value, '未绑定')

assert.deepStrictEqual(getProfileMenuItems().map((item) => item.routeName), [
  'ProfileInfo',
  'ProfileAccount'
])
