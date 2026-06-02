export const parseScoreText = (rawText) => {
  if (!rawText?.includes('测试完成')) {
    return null
  }

  const cases = rawText
    .split(/\r?\n/)
    .map(line => line.trim())
    .map(line => line.match(/^(\d+)\s+(\d{1,3})\s+[✔✓]?\s*(.+)$/))
    .filter(Boolean)
    .map(match => ({
      index: Number(match[1]),
      score: Number(match[2]),
      detail: match[3].trim()
    }))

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
