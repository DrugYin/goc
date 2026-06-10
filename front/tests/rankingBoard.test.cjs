const assert = require('assert')
const {
  buildRankingRows,
  formatRankingDateTime,
  getRankingDisplayName
} = require('../src/utils/rankingBoard')

assert.strictEqual(formatRankingDateTime('2026-06-05T09:08:07'), '2026-06-05 09:08:07')
assert.strictEqual(formatRankingDateTime(null), '-')

assert.strictEqual(getRankingDisplayName({ nickname: ' Alice ', username: 'alice' }), 'Alice')
assert.strictEqual(getRankingDisplayName({ nickname: '', username: 'bob' }), 'bob')
assert.strictEqual(getRankingDisplayName({}), '匿名用户')

const rows = buildRankingRows([
  {
    rank: 1,
    username: 'alice',
    displayName: 'Alice',
    completedCount: 5,
    lastCompletedAt: '2026-06-05T09:08:07'
  },
  {
    rank: 2,
    username: 'bob',
    displayName: 'bob',
    completedCount: 0,
    lastCompletedAt: null
  }
])

assert.deepStrictEqual(rows, [
  {
    rank: 1,
    username: 'alice',
    displayName: 'Alice',
    completedCount: 5,
    lastCompletedText: '2026-06-05 09:08:07'
  },
  {
    rank: 2,
    username: 'bob',
    displayName: 'bob',
    completedCount: 0,
    lastCompletedText: '-'
  }
])

assert.deepStrictEqual(buildRankingRows(null), [])
