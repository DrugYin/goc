const cleanDetail = (detail) => detail
  .replace(/^[✔✓]\s*/, '')
  .trim()

const createScoreResult = (cases, rawText) => {
  if (cases.length === 0) {
    return null
  }

  const averageScore = Math.round(cases.reduce((sum, item) => sum + item.score, 0) / cases.length)
  const uniqueDetails = [...new Set(cases.map(item => item.detail).filter(Boolean))]
  const detail = cases.length === 1
    ? (uniqueDetails[0] || '测试完成')
    : `${uniqueDetails[0] || '测试完成'} ${cases.length} 组`

  return {
    score: averageScore,
    detail,
    rawText,
    cases
  }
}

const parseLineCases = (rawText) => rawText
  .split(/\r?\n/)
  .map(line => line.trim())
  .map(line => line.match(/^(\d+)\s+(\d{1,3})\s+[✔✓]?\s*(.+)$/))
  .filter(Boolean)
  .map(match => ({
    index: Number(match[1]),
    score: Number(match[2]),
    detail: cleanDetail(match[3])
  }))
  .filter(item => item.score >= 0 && item.score <= 100)

const parseCompactCases = (rawText) => {
  const compactText = rawText.replace(/\s+/g, ' ').trim()
  const scoreBody = compactText.replace(/^.*?序号\s*得分\s*详情\s*/u, '')
  const rowPattern = /(?:^|\s)(\d+)\s+(\d{1,3})\s+(?:[✔✓]\s*)?(.+?)(?=\s+\d+\s+\d{1,3}\s+(?:[✔✓]\s*)?|$)/gu
  return [...scoreBody.matchAll(rowPattern)]
    .map(match => ({
      index: Number(match[1]),
      score: Number(match[2]),
      detail: cleanDetail(match[3])
    }))
    .filter(item => item.score >= 0 && item.score <= 100)
}

export const parseScoreRows = (rows, rawText = '') => {
  const cases = rows
    .map(cells => cells.map(cell => String(cell || '').trim()))
    .filter(cells => cells.length >= 3)
    .filter(cells => /^\d+$/.test(cells[0]) && /^\d{1,3}$/.test(cells[1]))
    .map(cells => ({
      index: Number(cells[0]),
      score: Number(cells[1]),
      detail: cleanDetail(cells.slice(2).join(' '))
    }))
    .filter(item => item.score >= 0 && item.score <= 100)

  return createScoreResult(cases, rawText)
}

export const parseScoreText = (rawText) => {
  if (!rawText?.includes('测试完成')) {
    return null
  }

  return createScoreResult(parseLineCases(rawText), rawText)
    || createScoreResult(parseCompactCases(rawText), rawText)
}
