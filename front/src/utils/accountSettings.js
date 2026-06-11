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
    value: String(user.username || '未设置'),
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

const buildProfileForm = (user = {}) => ({
  username: user.username || '',
  nickname: user.nickname?.trim() || '',
  email: user.email?.trim() || ''
})

const buildPasswordForm = () => ({
  currentPassword: '',
  newPassword: '',
  confirmPassword: ''
})

const isValidPassword = (password) => {
  if (!password || password.length < 8 || password.length > 64) {
    return false
  }
  return /[A-Za-z]/.test(password) && /\d/.test(password)
}

const validatePasswordForm = (form = {}) => {
  if (!form.currentPassword) {
    return { valid: false, message: '请输入当前密码' }
  }
  if (!isValidPassword(form.newPassword)) {
    return { valid: false, message: '新密码需为8-64位并包含字母和数字' }
  }
  if (form.newPassword !== form.confirmPassword) {
    return { valid: false, message: '两次输入的新密码不一致' }
  }
  return { valid: true, message: '' }
}

const mergeProfileUser = (currentUser = {}, profile = {}) => ({
  ...currentUser,
  username: profile.username || currentUser.username,
  nickname: profile.nickname,
  email: profile.email || '',
  forcePasswordChange: typeof profile.forcePasswordChange === 'boolean'
    ? profile.forcePasswordChange
    : currentUser.forcePasswordChange
})

const getProfileMenuItems = () => PROFILE_MENU_ITEMS.map((item) => ({ ...item }))

module.exports = {
  buildPasswordForm,
  buildProfileForm,
  buildAccountSecurityRows,
  validatePasswordForm,
  mergeProfileUser,
  getProfileMenuItems
}
