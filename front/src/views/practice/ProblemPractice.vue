<script setup>
import { computed, onBeforeUnmount, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ArrowLeft, Refresh } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'
import { currentConfig } from '@/config'
import { problemApis } from '@/api/problem'

const route = useRoute()
const router = useRouter()
const frameRef = ref(null)
const latestScore = ref(null)
const saveState = ref('等待提交')
const savedSignature = ref('')
let pollTimer = null

const problemId = computed(() => Number(route.params.id))
const problemTitle = computed(() => route.query.title || `题目 ${problemId.value}`)
const problemMeta = computed(() => route.query.customId ? `#${route.query.customId}` : '')
const proxyUrl = computed(() => `${currentConfig.baseURL}/problem/proxy/view/${problemId.value}`)

const parseScoreText = (rawText) => {
  const compactText = rawText.replace(/\s+/g, ' ').trim()
  const match = compactText.match(/(\d+)\s+(\d{1,3})\s+[✔✓]?\s*(.+)$/)
  if (!match) {
    return null
  }
  return {
    score: Number(match[2]),
    detail: match[3].trim(),
    rawText
  }
}

const readScoreFromFrame = () => {
  const rootDocument = frameRef.value?.contentDocument
  if (!rootDocument) {
    return null
  }
  const judgeFrames = [...rootDocument.querySelectorAll('iframe[id^="layui-layer-iframe"]')]
  for (const judgeFrame of judgeFrames) {
    const scoreDisplay = judgeFrame.contentDocument?.querySelector('#scoreDisplay')
    const rawText = scoreDisplay?.innerText?.trim()
    if (rawText?.includes('测试完成')) {
      return parseScoreText(rawText)
    }
  }
  return null
}

const saveScore = async (scoreResult) => {
  const signature = `${scoreResult.score}:${scoreResult.detail}:${scoreResult.rawText}`
  if (signature === savedSignature.value) {
    return
  }
  savedSignature.value = signature
  latestScore.value = scoreResult
  saveState.value = '保存中'
  try {
    await problemApis.saveProblemScore({
      problemId: problemId.value,
      score: scoreResult.score,
      detail: scoreResult.detail,
      rawText: scoreResult.rawText
    })
    saveState.value = '已保存'
    ElMessage.success('成绩已保存')
  } catch (error) {
    savedSignature.value = ''
    saveState.value = '保存失败'
  }
}

const pollScore = () => {
  try {
    const scoreResult = readScoreFromFrame()
    if (scoreResult) {
      saveScore(scoreResult)
    }
  } catch (error) {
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

const returnToProblemList = () => {
  const listQuery = Object.fromEntries(
    Object.entries(route.query).filter(([key]) => !['title', 'customId'].includes(key))
  )
  router.push({
    name: 'home',
    query: listQuery
  })
}

onBeforeUnmount(() => {
  window.clearInterval(pollTimer)
})
</script>

<template>
  <div class="practice-page">
    <div class="practice-toolbar">
      <div class="title-group">
        <el-button :icon="ArrowLeft" text @click="returnToProblemList">返回题库</el-button>
        <div>
          <div class="problem-title">{{ problemTitle }}</div>
          <div class="problem-meta">{{ problemMeta }}</div>
        </div>
      </div>
      <div class="score-strip">
        <span class="score-value">{{ latestScore?.score ?? '--' }}</span>
        <span class="score-detail">{{ latestScore?.detail || saveState }}</span>
        <el-button :icon="Refresh" circle @click="reloadPractice" />
      </div>
    </div>

    <iframe
      ref="frameRef"
      class="practice-frame"
      :src="proxyUrl"
      title="GoC Practice"
      @load="startPolling"
    />
  </div>
</template>

<style scoped>
.practice-page {
  min-height: calc(100vh - 52px);
  display: flex;
  flex-direction: column;
  background: #f6f8fb;
}

.practice-toolbar {
  min-height: 64px;
  padding: 10px 18px;
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 16px;
  border-bottom: 1px solid #d8dee8;
  background: #ffffff;
  box-sizing: border-box;
}

.title-group {
  display: flex;
  align-items: center;
  gap: 12px;
  min-width: 0;
}

.problem-title {
  font-size: 16px;
  font-weight: 700;
  color: #1f2a37;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.problem-meta {
  min-height: 18px;
  font-size: 12px;
  color: #667085;
}

.score-strip {
  min-width: 210px;
  height: 42px;
  display: flex;
  align-items: center;
  justify-content: flex-end;
  gap: 10px;
  color: #1f2a37;
}

.score-value {
  min-width: 44px;
  font-size: 28px;
  line-height: 1;
  font-weight: 800;
  color: #0f766e;
  text-align: right;
}

.score-detail {
  min-width: 72px;
  max-width: 180px;
  font-size: 14px;
  color: #475467;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.practice-frame {
  flex: 1;
  width: 100%;
  min-height: calc(100vh - 126px);
  border: 0;
  background: #ffffff;
}

@media (max-width: 720px) {
  .practice-toolbar {
    align-items: flex-start;
    flex-direction: column;
  }

  .score-strip {
    width: 100%;
    justify-content: flex-start;
  }
}
</style>
