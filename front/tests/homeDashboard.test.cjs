const assert = require('assert')
const {
  buildContestCards,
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
