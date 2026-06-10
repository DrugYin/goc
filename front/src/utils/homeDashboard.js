const { formatDateTime } = require('./format')

const formatDateTimeText = formatDateTime
const WEEKDAY_LABELS = ['周日', '周一', '周二', '周三', '周四', '周五', '周六']

const padNumber = (value) => String(value).padStart(2, '0')

const toDateKey = (date) => {
  const current = new Date(date)
  return `${current.getFullYear()}-${padNumber(current.getMonth() + 1)}-${padNumber(current.getDate())}`
}

const addDays = (date, amount) => {
  const current = new Date(date)
  current.setHours(0, 0, 0, 0)
  current.setDate(current.getDate() + amount)
  return current
}

const getContestStatus = (contest, now = Date.now()) => {
  const start = new Date(contest.startTime).getTime()
  const end = new Date(contest.endTime).getTime()

  if (Number.isNaN(start) || Number.isNaN(end)) {
    return { label: '待确认', tone: 'info' }
  }
  if (now < start) return { label: '未开始', tone: 'info' }
  if (now > end) return { label: '已结束', tone: 'warning' }
  return { label: '进行中', tone: 'success' }
}

const formatDurationText = (contest) => {
  const start = new Date(contest.startTime).getTime()
  const end = new Date(contest.endTime).getTime()
  if (Number.isNaN(start) || Number.isNaN(end) || end <= start) return '-'

  const totalSeconds = Math.floor((end - start) / 1000)
  const hours = Math.floor(totalSeconds / 3600)
  const minutes = Math.floor((totalSeconds % 3600) / 60)
  const seconds = totalSeconds % 60
  return `${String(hours).padStart(2, '0')} 小时 ${String(minutes).padStart(2, '0')} 分 ${String(seconds).padStart(2, '0')} 秒`
}

const buildContestCards = (contests = [], now = Date.now()) => {
  return [...contests]
    .sort((a, b) => new Date(b.startTime).getTime() - new Date(a.startTime).getTime())
    .map((contest) => ({
      ...contest,
      status: getContestStatus(contest, now),
      typeLabel: contest.type === 'PUBLIC' ? '公开赛' : '账号赛',
      startText: formatDateTimeText(contest.startTime),
      endText: formatDateTimeText(contest.endTime),
      durationText: formatDurationText(contest)
    }))
}

const buildWeekDays = (now = new Date()) => {
  const today = addDays(now, 0)
  return Array.from({ length: 7 }, (_, index) => {
    const date = addDays(today, index)
    return {
      label: WEEKDAY_LABELS[date.getDay()],
      day: index === 0 ? '今天' : String(date.getDate()),
      active: index === 0
    }
  })
}

const resolveHeatmapLevel = (submitCount) => {
  if (submitCount >= 5) return 3
  if (submitCount >= 3) return 2
  if (submitCount >= 1) return 1
  return 0
}

const buildHeatmapCells = (days = [], now = new Date(), totalDays = 112) => {
  const normalizedDays = Math.max(1, Number(totalDays) || 112)
  const today = addDays(now, 0)
  const startDate = addDays(today, -(normalizedDays - 1))
  const countMap = new Map((Array.isArray(days) ? days : []).map((day) => [day.date, day]))

  return Array.from({ length: normalizedDays }, (_, index) => {
    const date = addDays(startDate, index)
    const dateKey = toDateKey(date)
    const source = countMap.get(dateKey) || {}
    const submitCount = Number(source.submitCount || 0)
    const completedCount = Number(source.completedCount || 0)
    return {
      date: dateKey,
      submitCount,
      completedCount,
      level: resolveHeatmapLevel(submitCount),
      isToday: dateKey === toDateKey(today)
    }
  })
}

const buildMonthLabels = (cells = []) => {
  const labels = []
  let previousMonth = null
  cells.forEach((cell, index) => {
    const [, monthValue] = String(cell.date || '').split('-')
    if (!monthValue || monthValue === previousMonth) return
    previousMonth = monthValue
    labels.push({
      label: `${Number(monthValue)}月`,
      index
    })
  })
  return labels
}

const buildHeatmapStats = (heatmap = {}) => [
  { label: '连续提交', value: String(heatmap.currentStreak || 0), unit: '天' },
  { label: '本月通过', value: String(heatmap.monthCompleted || 0), unit: '次' },
  { label: '本月提交', value: String(heatmap.monthSubmissions || 0), unit: '次' }
]

module.exports = {
  buildHeatmapCells,
  buildHeatmapStats,
  buildContestCards,
  buildMonthLabels,
  buildWeekDays,
  formatDateTimeText,
  getContestStatus
}
