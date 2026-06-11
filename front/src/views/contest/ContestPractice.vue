<script setup>
import { computed, onMounted, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ArrowLeft, Refresh } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'
import { currentConfig } from '@/config'
import { contestApis } from '@/api/contest'
import { authState } from '@/utils/auth'
import { getContestJoined, getContestToken } from '@/utils/contestAuth'
import { useScorePolling } from '@/composables/useScorePolling'

const route = useRoute()
const router = useRouter()
const frameRef = ref(null)
const frameLoading = ref(true)

const contestId = computed(() => Number(route.params.contestId))
const problemId = computed(() => Number(route.params.problemId))
const problemTitle = computed(() => route.query.title || `题目 ${problemId.value}`)
const problemMeta = computed(() => route.query.customId ? `#${route.query.customId}` : '')
const proxyUrl = computed(() => `${currentConfig.baseURL}/problem/proxy/view/${problemId.value}`)

const { latestScore, saveState, setLatestScore, startPolling, reloadPractice } = useScorePolling(frameRef, async (scoreResult) => {
  await contestApis.submitContestScore(contestId.value, {
    problemId: problemId.value,
    score: scoreResult.score,
    detail: scoreResult.detail,
    rawText: scoreResult.rawText
  }, getContestToken(contestId.value))
  ElMessage.success('比赛成绩已保存')
})

const handleFrameLoad = () => {
  frameLoading.value = false
  startPolling()
}

const reloadFrame = () => {
  frameLoading.value = true
  reloadPractice()
}

const loadLatestScore = async () => {
  try {
    const res = await contestApis.getLatestContestSubmission(
      contestId.value,
      problemId.value,
      getContestToken(contestId.value)
    )
    setLatestScore(res.data)
  } catch {
    // 没有参赛身份或暂无提交时保持默认等待状态。
  }
}

const ensureContestEntry = () => {
  if (getContestToken(contestId.value) || getContestJoined(contestId.value, authState.user?.id)) {
    return true
  }
  ElMessage.warning('请先加入比赛')
  router.replace({ name: 'ContestDetail', params: { id: contestId.value } })
  return false
}

onMounted(() => {
  if (ensureContestEntry()) {
    loadLatestScore()
  }
})
</script>

<template>
  <div class="practice-page">
    <div class="practice-toolbar">
      <div class="title-group">
        <el-button :icon="ArrowLeft" text @click="router.push({ name: 'ContestDetail', params: { id: contestId } })">返回比赛</el-button>
        <div>
          <div class="problem-title">{{ problemTitle }}</div>
          <div class="problem-meta">{{ problemMeta }}</div>
        </div>
      </div>
      <div class="score-strip">
        <span class="score-value">{{ latestScore?.score ?? '--' }}</span>
        <span class="score-detail">{{ latestScore?.detail || saveState }}</span>
        <el-button :icon="Refresh" circle @click="reloadFrame" />
      </div>
    </div>

    <div class="practice-frame-shell">
      <div v-if="frameLoading" class="practice-loading" role="status" aria-live="polite">
        <span class="loading-spinner" />
        <span>题目加载中</span>
      </div>
      <iframe
        ref="frameRef"
        class="practice-frame"
        :src="proxyUrl"
        title="GoC Contest Practice"
        @load="handleFrameLoad"
      />
    </div>
  </div>
</template>

<style scoped>
.practice-page {
  min-height: calc(100vh - var(--header-height));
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
}
.score-value {
  min-width: 44px;
  font-size: 28px;
  font-weight: 800;
  color: #0f766e;
  text-align: right;
}
.score-detail {
  min-width: 72px;
  max-width: 180px;
  color: #475467;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}
.practice-frame-shell {
  flex: 1;
  position: relative;
  min-height: calc(100vh - 126px);
  background: #ffffff;
}
.practice-frame {
  display: block;
  width: 100%;
  height: 100%;
  min-height: inherit;
  border: 0;
  background: #ffffff;
}
.practice-loading {
  position: absolute;
  inset: 0;
  z-index: 2;
  display: grid;
  place-content: center;
  gap: 12px;
  color: #475467;
  font-size: 15px;
  font-weight: 600;
  background: rgba(255, 255, 255, 0.72);
  backdrop-filter: blur(3px);
}
.loading-spinner {
  width: 38px;
  height: 38px;
  justify-self: center;
  border: 3px solid #d1fadf;
  border-top-color: #18a058;
  border-radius: 50%;
  animation: spin 0.8s linear infinite;
}
@keyframes spin {
  to {
    transform: rotate(360deg);
  }
}
</style>
