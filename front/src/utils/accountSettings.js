const PROFILE_MENU_ITEMS = [
  {
    routeName: 'ProfileInfo',
    path: '/profile/info',
    label: '个人资料',
    icon: 'User'
  },
  {
    routeName: 'ProfileAccount',
    path: '/profile/account',
    label: '账号安全',
    icon: 'Lock'
  }
]

const buildAccountSecurityRows = (user = {}) => [
  {
    key: 'account',
    label: '账号',
    value: String(user.id || user.username || '未设置'),
    icon: 'User'
  },
  {
    key: 'email',
    label: '电子邮箱',
    value: user.email || '未绑定',
    icon: 'Message'
  },
  {
    key: 'password',
    label: '密码',
    value: '********',
    icon: 'Lock'
  }
]

const getProfileMenuItems = () => PROFILE_MENU_ITEMS.map((item) => ({ ...item }))

module.exports = {
  buildAccountSecurityRows,
  getProfileMenuItems
}
