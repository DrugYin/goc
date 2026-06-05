const formatRankingDateTime = (value) => {
  if (!value) return '-'
  return String(value).replace('T', ' ').slice(0, 19)
}

const getRankingDisplayName = (row = {}) => {
  const nickname = String(row.nickname || '').trim()
  if (nickname) return nickname
  const username = String(row.username || '').trim()
  if (username) return username
  return '匿名用户'
}

const buildRankingRows = (rows = []) => {
  if (!Array.isArray(rows)) return []
  return rows.map((row, index) => ({
    rank: Number(row.rank || index + 1),
    username: row.username || '',
    displayName: row.displayName || getRankingDisplayName(row),
    completedCount: Number(row.completedCount || 0),
    lastCompletedText: formatRankingDateTime(row.lastCompletedAt)
  }))
}

module.exports = {
  buildRankingRows,
  formatRankingDateTime,
  getRankingDisplayName
}
