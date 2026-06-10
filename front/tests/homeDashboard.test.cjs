const assert = require('assert')
const {
  buildHeatmapCells,
  buildHeatmapStats,
  buildContestCards,
  buildMonthLabels,
  buildWeekDays,
  getContestStatus,
  formatDateTimeText
} = require('../src/utils/homeDashboard')

const now = new Date('2026-04-21T12:30:00').getTime()

assert.deepStrictEqual(getContestStatus({
  startTime: '2026-04-21T12:00:00',
  endTime: '2026-04-21T17:00:00'
}, now), {
  label: '进行中',
  tone: 'success'
})

assert.deepStrictEqual(getContestStatus({
  startTime: '2026-04-22T12:00:00',
  endTime: '2026-04-22T17:00:00'
}, now), {
  label: '未开始',
  tone: 'info'
})

assert.strictEqual(formatDateTimeText('2026-04-21T12:30:00'), '2026-04-21 12:30:00')

const cards = buildContestCards([
  {
    id: 1,
    title: '春季多校联合组队训练赛第九场',
    type: 'ACCOUNT',
    startTime: '2026-04-19T12:30:00',
    endTime: '2026-04-19T17:30:00'
  },
  {
    id: 2,
    title: '春季多校联合组队训练赛第十场',
    type: 'PUBLIC',
    startTime: '2026-04-21T12:30:00',
    endTime: '2026-04-21T17:30:00'
  }
], now)

assert.deepStrictEqual(cards.map((card) => card.title), [
  '春季多校联合组队训练赛第十场',
  '春季多校联合组队训练赛第九场'
])
assert.deepStrictEqual(cards[0].status, {
  label: '进行中',
  tone: 'success'
})
assert.strictEqual(cards[0].typeLabel, '公开赛')

const weekDays = buildWeekDays(new Date('2026-06-10T12:00:00'))
assert.deepStrictEqual(weekDays.slice(0, 3), [
  { label: '周三', day: '今天', active: true },
  { label: '周四', day: '11', active: false },
  { label: '周五', day: '12', active: false }
])

const heatmapCells = buildHeatmapCells([
  { date: '2026-06-08', submitCount: 1, completedCount: 0 },
  { date: '2026-06-09', submitCount: 3, completedCount: 1 },
  { date: '2026-06-10', submitCount: 6, completedCount: 2 }
], new Date('2026-06-10T12:00:00'), 7)

assert.strictEqual(heatmapCells.length, 7)
assert.deepStrictEqual(heatmapCells.slice(-3).map((cell) => ({
  date: cell.date,
  submitCount: cell.submitCount,
  completedCount: cell.completedCount,
  level: cell.level,
  isToday: cell.isToday
})), [
  { date: '2026-06-08', submitCount: 1, completedCount: 0, level: 1, isToday: false },
  { date: '2026-06-09', submitCount: 3, completedCount: 1, level: 2, isToday: false },
  { date: '2026-06-10', submitCount: 6, completedCount: 2, level: 3, isToday: true }
])

assert.deepStrictEqual(buildMonthLabels(heatmapCells), [
  { label: '6月', index: 0 }
])

assert.deepStrictEqual(buildHeatmapStats({
  currentStreak: 2,
  monthCompleted: 5,
  monthSubmissions: 9
}), [
  { label: '连续提交', value: '2', unit: '天' },
  { label: '本月通过', value: '5', unit: '次' },
  { label: '本月提交', value: '9', unit: '次' }
])
