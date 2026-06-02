const SCORE_COMPLETED_TEXT = '测试完成'

const cleanDetail = (detail) => detail
  .replace(/^[✔✓]\s*/, '')
  .trim()

const isValidCase = (item) => item.score >= 0 && item.score <= 100

const createCaseFromMatch = (match) => ({
  index: Number(match[1]),
  score: Number(match[2]),
  detail: cleanDetail(match[3])
})

const createScoreResult = (cases, rawText) => {
  if (cases.length === 0) {
    return null
  }

  const averageScore = Math.round(cases.reduce((sum, item) => sum + item.score, 0) / cases.length)
  const uniqueDetails = [...new Set(cases.map(item => item.detail).filter(Boolean))]
  const detail = cases.length === 1
    ? (uniqueDetails[0] || SCORE_COMPLETED_TEXT)
    : `${uniqueDetails[0] || SCORE_COMPLETED_TEXT} ${cases.length} 组`

  return {
    score: averageScore,
    detail,
    rawText,
    cases
  }
}

const parseLineCases = (rawText) => {
  const cases = []
  for (const line of rawText.split(/\r?\n/)) {
    const match = line.trim().match(/^(\d+)\s+(\d{1,3})\s+[✔✓]?\s*(.+)$/)
    if (match) {
      const item = createCaseFromMatch(match)
      if (isValidCase(item)) cases.push(item)
    }
  }
  return cases
}

const parseCompactCases = (rawText) => {
  const compactText = rawText.replace(/\s+/g, ' ').trim()
  const scoreBody = compactText.replace(/^.*?序号\s*得分\s*详情\s*/u, '')
  const rowPattern = /(?:^|\s)(\d+)\s+(\d{1,3})\s+(?:[✔✓]\s*)?(.+?)(?=\s+\d+\s+\d{1,3}\s+(?:[✔✓]\s*)?|$)/gu
  const cases = []
  for (const match of scoreBody.matchAll(rowPattern)) {
    const item = createCaseFromMatch(match)
    if (isValidCase(item)) cases.push(item)
  }
  return cases
}

export const parseScoreRows = (rows, rawText = '') => {
  const cases = rows
    .map(cells => cells.map(cell => String(cell || '').trim()))
    .filter(cells => cells.length >= 3 && /^\d+$/.test(cells[0]) && /^\d{1,3}$/.test(cells[1]))
    .map(cells => ({
      index: Number(cells[0]),
      score: Number(cells[1]),
      detail: cleanDetail(cells.slice(2).join(' '))
    }))
    .filter(isValidCase)

  return createScoreResult(cases, rawText)
}

export const parseScoreText = (rawText) => {
  if (!rawText?.includes(SCORE_COMPLETED_TEXT)) {
    return null
  }

  return createScoreResult(parseLineCases(rawText), rawText)
    || createScoreResult(parseCompactCases(rawText), rawText)
}
