import { onBeforeUnmount, ref } from 'vue'
import { parseScoreRows, parseScoreText } from '@/utils/scoreParser'

export function useScorePolling(frameRef, saveCallback) {
  const latestScore = ref(null)
  const saveState = ref('等待提交')
  const savedSignature = ref('')
  let pollTimer = null

  const readScoreFromFrame = () => {
    const rootDocument = frameRef.value?.contentDocument
    if (!rootDocument) return null
    for (const judgeFrame of rootDocument.querySelectorAll('iframe[id^="layui-layer-iframe"]')) {
      const scoreDisplay = judgeFrame.contentDocument?.querySelector('#scoreDisplay')
      const rawText = scoreDisplay?.innerText?.trim()
      if (rawText?.includes('测试完成')) {
        const scoreRows = [...scoreDisplay.querySelectorAll('tr')]
          .map(row => [...row.children].map(cell => cell.innerText.trim()))
        return parseScoreRows(scoreRows, rawText) || parseScoreText(rawText)
      }
    }
    return null
  }

  const saveScore = async (scoreResult) => {
    const signature = `${scoreResult.score}:${scoreResult.detail}:${scoreResult.rawText}`
    if (signature === savedSignature.value) return
    savedSignature.value = signature
    latestScore.value = scoreResult
    saveState.value = '保存中'
    try {
      await saveCallback(scoreResult)
      saveState.value = '已保存'
    } catch {
      savedSignature.value = ''
      saveState.value = '保存失败'
    }
  }

  const setLatestScore = (scoreResult) => {
    if (!scoreResult) return
    latestScore.value = scoreResult
    savedSignature.value = `${scoreResult.score}:${scoreResult.detail}:${scoreResult.rawText}`
    saveState.value = '上次提交'
  }

  const pollScore = () => {
    try {
      const scoreResult = readScoreFromFrame()
      if (scoreResult) {
        saveScore(scoreResult)
        window.clearInterval(pollTimer)
      }
    } catch {
      saveState.value = '等待同源代理'
    }
  }

  const startPolling = () => {
    window.clearInterval(pollTimer)
    saveState.value = '等待提交'
    pollTimer = window.setInterval(pollScore, 1000)
  }

  const reloadPractice = () => {
    latestScore.value = null
    savedSignature.value = ''
    frameRef.value?.contentWindow?.location.reload()
    startPolling()
  }

  onBeforeUnmount(() => {
    window.clearInterval(pollTimer)
  })

  return {
    latestScore,
    saveState,
    setLatestScore,
    startPolling,
    reloadPractice
  }
}
