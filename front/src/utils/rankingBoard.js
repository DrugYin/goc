const { formatDateTime } = require('./format')

const formatRankingDateTime = formatDateTime

const buildRankingRows = (rows = []) => {
  if (!Array.isArray(rows)) return []
  return rows.map((row, index) => ({
    rank: Number(row.rank || index + 1),
    username: row.username || '',
    displayName: row.displayName || '',
    completedCount: Number(row.completedCount || 0),
    lastCompletedText: formatRankingDateTime(row.lastCompletedAt)
  }))
}

module.exports = {
  buildRankingRows,
  formatRankingDateTime
}
