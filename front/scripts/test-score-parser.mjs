import { parseScoreRows, parseScoreText } from '../src/utils/scoreParser.js'

const assertScore = (result, expectedScore, expectedDetail, expectedCases, label) => {
  if (!result) {
    throw new Error(`${label} 期望解析出成绩，实际为空`)
  }

  if (result.score !== expectedScore) {
    throw new Error(`${label} 期望平均分 ${expectedScore}，实际 ${result.score}`)
  }

  if (result.detail !== expectedDetail) {
    throw new Error(`${label} 期望详情 ${expectedDetail}，实际 ${result.detail}`)
  }

  if (result.cases.length !== expectedCases) {
    throw new Error(`${label} 期望 ${expectedCases} 组测试，实际 ${result.cases.length}`)
  }
}

const lineText = `测试完成!
序号 得分 详情
1 100 ✔ 图形正确
2 100 ✔ 图形正确
3 100 ✔ 图形正确
4 100 ✔ 图形正确`

assertScore(parseScoreText(lineText), 100, '图形正确 4 组', 4, '换行文本')

const compactText = '测试完成! 序号 得分 详情 1 100 ✔ 图形正确 2 100 ✔ 图形正确 3 0 图形尺寸大小误差比较大 4 0 图形尺寸大小误差比较大'

assertScore(parseScoreText(compactText), 50, '图形正确 4 组', 4, '压平文本')

const tableRows = [
  ['序号', '得分', '详情'],
  ['1', '100', '✔ 图形正确'],
  ['2', '100', '✔ 图形正确'],
  ['3', '0', '图形尺寸大小误差比较大'],
  ['4', '0', '图形尺寸大小误差比较大']
]

assertScore(parseScoreRows(tableRows, compactText), 50, '图形正确 4 组', 4, '表格行')

console.log('score parser ok')
