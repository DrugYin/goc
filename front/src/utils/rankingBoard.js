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

const findProblemScore = (row, problemId) => {
  return row.problemScores?.find((item) => item.problemId === problemId)
}

const isAcceptedScore = (score) => Number(score || 0) >= 100

const hasSubmissionScore = (score) => Boolean(score?.submitTime)

module.exports = {
  buildRankingRows,
  formatRankingDateTime,
  findProblemScore,
  isAcceptedScore,
  hasSubmissionScore
}
