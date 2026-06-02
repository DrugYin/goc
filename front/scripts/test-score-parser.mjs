import { parseScoreText } from '../src/utils/scoreParser.js'

const rawText = `测试完成!
序号 得分 详情
1 100 ✔ 图形正确
2 100 ✔ 图形正确
3 100 ✔ 图形正确
4 100 ✔ 图形正确`

const result = parseScoreText(rawText)

if (result.score !== 100) {
  throw new Error(`期望平均分 100，实际 ${result.score}`)
}

if (result.detail !== '图形正确 4 组') {
  throw new Error(`期望详情包含组数，实际 ${result.detail}`)
}

if (result.cases.length !== 4) {
  throw new Error(`期望 4 组测试，实际 ${result.cases.length}`)
}

console.log('score parser ok')
