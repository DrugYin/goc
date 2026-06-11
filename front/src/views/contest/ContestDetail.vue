<script setup>
import { computed, onMounted, reactive, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import {
  DataAnalysis,
  Histogram,
  House,
  Key,
  Monitor,
  Refresh,
  Tickets,
  Trophy,
  User
} from '@element-plus/icons-vue'
import { contestApis } from '@/api/contest'
import { authState, isLoggedIn } from '@/utils/auth'
import { formatDateTime } from '@/utils/format'
import {
  getContestJoined,
  getContestToken,
  setContestJoined,
  setContestSession
} from '@/utils/contestAuth'

const route = useRoute()
const router = useRouter()
const contestId = computed(() => Number(route.params.id))
const contest = ref(null)
const problems = ref([])
const ranking = ref([])
const submissions = ref([])
const loading = ref(false)
const submissionLoading = ref(false)
const activeView = ref('home')
const loginForm = reactive({ username: '', password: '' })
const submissionFilters = reactive({
  status: '',
  problemId: '',
  userKeyword: ''
})

const contestToken = computed(() => getContestToken(contestId.value))
const hasJoinedPublicContest = computed(() => getContestJoined(contestId.value, authState.user?.id))
const isAccountContest = computed(() => contest.value?.type === 'ACCOUNT')
const canEnter = computed(() => {
  if (!contest.value) return false
  return isAccountContest.value ? Boolean(contestToken.value) : Boolean(isLoggedIn.value && hasJoinedPublicContest.value)
})
const showEntryCard = computed(() => Boolean(contest.value && !canEnter.value))

const navItems = [
  { key: 'home', label: '首页', icon: House },
  { key: 'problems', label: '题目', icon: Tickets },
  { key: 'submissions', label: '测评', icon: DataAnalysis },
  { key: 'ranking', label: '排名', icon: Histogram }
]

const setActiveView = (key) => {
  if (key !== 'home' && !canEnter.value) {
    ElMessage.warning(isAccountContest.value ? '请先登录比赛账号' : '请先加入比赛')
    return
  }
  activeView.value = key
}

const statusMeta = computed(() => {
  if (!contest.value) return { label: '', className: 'waiting', tagType: 'info' }
  const now = Date.now()
  const start = new Date(contest.value.startTime).getTime()
  const end = new Date(contest.value.endTime).getTime()
  if (now < start) return { label: '未开始', className: 'waiting', tagType: 'info' }
  if (now > end) return { label: '已结束', className: 'ended', tagType: 'danger' }
  return { label: '进行中', className: 'running', tagType: 'success' }
})

const contestTitle = computed(() => contest.value?.title || '比赛')
const contestTypeText = computed(() => contest.value?.type === 'PUBLIC' ? '公开赛' : '账号赛')
const participantCount = computed(() => ranking.value.length)
const totalScore = computed(() => problems.value.length * 100)

const problemStats = computed(() => {
  return problems.value.map((problem) => {
    const scores = ranking.value
      .map((row) => findProblemScore(row, problem.id))
      .filter((score) => isAcceptedScore(score?.score))
    const solved = scores.length
    const best = findFirstSolved(problem.id)
    const rate = participantCount.value ? ((solved / participantCount.value) * 100).toFixed(2) : '0.00'
    return {
      ...problem,
      solved,
      attempts: ranking.value.length,
      rate,
      firstSolved: best
    }
  })
})

const submissionRows = computed(() => {
  return submissions.value.map((submission) => ({
    id: submission.id,
    participantName: submission.participantName,
    problemTitle: formatSubmissionProblemTitle(submission),
    submitTime: submission.submitTime,
    score: submission.score ?? 0,
    status: isAcceptedScore(submission.score) ? '答案正确' : (submission.detail || '未通过')
  }))
})

const buildSubmissionQuery = () => {
  const params = {}
  if (submissionFilters.status) {
    params.status = submissionFilters.status
  }
  if (submissionFilters.problemId) {
    params.problemId = submissionFilters.problemId
  }
  const userKeyword = submissionFilters.userKeyword.trim()
  if (userKeyword) {
    params.userKeyword = userKeyword
  }
  return params
}

const loadSubmissions = async () => {
  submissionLoading.value = true
  try {
    const submissionRes = await contestApis.getContestSubmissions(
      contestId.value,
      buildSubmissionQuery(),
      contestToken.value
    )
    submissions.value = submissionRes.data || []
  } catch {
    submissions.value = []
  } finally {
    submissionLoading.value = false
  }
}

const resetSubmissionFilters = async () => {
  submissionFilters.status = ''
  submissionFilters.problemId = ''
  submissionFilters.userKeyword = ''
  await loadSubmissions()
}

const loadDetail = async () => {
  loading.value = true
  try {
    const [contestRes, problemRes, rankingRes] = await Promise.all([
      contestApis.getContest(contestId.value),
      contestApis.getContestProblems(contestId.value),
      contestApis.getRanking(contestId.value, contestToken.value)
    ])
    contest.value = contestRes.data
    if (contest.value?.joined) {
      setContestJoined(contestId.value, authState.user?.id)
    }
    problems.value = problemRes.data || []
    ranking.value = rankingRes.data || []
    await loadSubmissions()
  } finally {
    loading.value = false
  }
}

const joinPublicContest = async () => {
  if (!isLoggedIn.value) {
    router.push({ name: 'login', query: { redirect: route.fullPath } })
    return
  }
  await contestApis.joinContest(contestId.value)
  setContestJoined(contestId.value, authState.user?.id)
  ElMessage.success('已加入比赛')
  await loadDetail()
}

const loginContestAccount = async () => {
  const res = await contestApis.loginContestAccount(contestId.value, loginForm)
  setContestSession(contestId.value, res.data)
  ElMessage.success('比赛账号登录成功')
  loginForm.username = ''
  loginForm.password = ''
  await loadDetail()
}

const openProblem = (problem) => {
  if (!canEnter.value) {
    ElMessage.warning(isAccountContest.value ? '请先登录比赛账号' : '请先登录并加入比赛')
    return
  }
  router.push({
    name: 'ContestPractice',
    params: { contestId: contestId.value, problemId: problem.id },
    query: {
      title: problem.title,
      customId: problem.customId
    }
  })
}

const openPublicRanking = () => {
  router.push({ name: 'ContestPublicRanking', params: { id: contestId.value } })
}

const findProblemScore = (row, problemId) => {
  return row.problemScores?.find((item) => item.problemId === problemId)
}

const isAcceptedScore = (score) => Number(score || 0) >= 100

const hasSubmissionScore = (score) => Boolean(score?.submitTime)

const formatSubmissionProblemTitle = (submission) => {
  if (submission.problemCustomId) {
    return `${submission.problemCustomId}.${submission.problemTitle || '未知题目'}`
  }
  return submission.problemTitle || '未知题目'
}

const findFirstSolved = (problemId) => {
  return ranking.value
    .map((row) => ({
      participantName: row.participantName,
      className: row.className,
      score: findProblemScore(row, problemId)
    }))
    .filter((item) => isAcceptedScore(item.score?.score) && item.score?.submitTime)
    .sort((a, b) => new Date(a.score.submitTime).getTime() - new Date(b.score.submitTime).getTime())[0]
}

const formatFinishTime = (value) => value ? formatDateTime(value) : '-'

onMounted(loadDetail)
</script>

<template>
  <main v-loading="loading" class="contest-workbench">
    <header class="contest-topbar">
      <button class="brand-lockup" type="button" @click="setActiveView('home')">
        <img src="@/assets/logo.png" alt="GoC" />
        <span>CREATIVE</span>
      </button>
      <h1>{{ contestTitle }}</h1>
      <div class="top-actions">
        <el-tag :type="statusMeta.tagType" round>{{ statusMeta.label }}</el-tag>
        <el-button :icon="Monitor" @click="openPublicRanking">外榜</el-button>
        <el-button :icon="Refresh" circle @click="loadDetail" />
      </div>
    </header>

    <div class="contest-shell">
      <aside class="contest-sidebar">
        <button
          v-for="item in navItems"
          :key="item.key"
          class="side-nav-item"
          :class="{ active: activeView === item.key, locked: item.key !== 'home' && !canEnter }"
          type="button"
          @click="setActiveView(item.key)"
        >
          <el-icon><component :is="item.icon" /></el-icon>
          <span>{{ item.label }}</span>
        </button>
      </aside>

      <section class="contest-stage">
        <template v-if="activeView === 'home'">
          <div class="home-grid">
            <article class="title-card">
              <div class="contest-name">{{ contestTitle }}</div>
              <p>{{ contest?.description || '暂无比赛说明' }}</p>
            </article>

            <div class="home-aside">
              <article v-if="showEntryCard" class="entry-card">
                <template v-if="contest?.type === 'PUBLIC'">
                  <div>
                    <h2>加入比赛</h2>
                    <p>{{ authState.user?.nickname || authState.user?.username || '当前账号' }}</p>
                  </div>
                  <el-button type="primary" :icon="Trophy" @click="joinPublicContest">加入比赛</el-button>
                </template>
                <template v-else>
                  <el-form class="account-form" @submit.prevent>
                    <h2>比赛账号登录</h2>
                    <el-input v-model="loginForm.username" placeholder="比赛账号" />
                    <el-input v-model="loginForm.password" type="password" show-password placeholder="密码" />
                    <el-button type="primary" :icon="Key" @click="loginContestAccount">登录比赛账号</el-button>
                  </el-form>
                </template>
              </article>

              <article class="info-card">
                <h2>比赛信息</h2>
                <div class="info-row">
                  <span>比赛类型</span>
                  <div class="tag-list">
                    <el-tag type="success">{{ contestTypeText }}</el-tag>
                    <el-tag>线上赛</el-tag>
                  </div>
                </div>
                <div class="info-row">
                  <span>参赛人数</span>
                  <strong>{{ participantCount }} 人</strong>
                </div>
                <div class="info-row">
                  <span>题目数量</span>
                  <strong>{{ problems.length }} 题</strong>
                </div>
              </article>

              <article class="status-card" :class="statusMeta.className">
                {{ statusMeta.label ? `竞赛${statusMeta.label}` : '竞赛状态加载中' }}
              </article>

              <article class="timeline-card">
                <h2>时间线</h2>
                <div class="timeline-item start">
                  <span class="dot"></span>
                  <div>
                    <strong>比赛开始时间</strong>
                    <p>{{ formatDateTime(contest?.startTime) }}</p>
                  </div>
                </div>
                <div class="timeline-item end">
                  <span class="dot"></span>
                  <div>
                    <strong>比赛结束时间</strong>
                    <p>{{ formatDateTime(contest?.endTime) }}</p>
                  </div>
                </div>
              </article>
            </div>
          </div>
        </template>

        <template v-else-if="activeView === 'problems'">
          <article class="table-card">
            <table class="problem-table">
              <thead>
                <tr>
                  <th>状态</th>
                  <th>题目</th>
                  <th>一血</th>
                  <th>解决/参赛</th>
                  <th>通过率</th>
                </tr>
              </thead>
              <tbody>
                <tr v-for="problem in problemStats" :key="problem.id">
                  <td>
                    <span class="status-dot" :class="{ solved: problem.solved > 0 }"></span>
                  </td>
                  <td>
                    <button class="problem-link" type="button" @click="openProblem(problem)">
                      {{ problem.customId }}. {{ problem.title }}
                    </button>
                  </td>
                  <td>
                    <div v-if="problem.firstSolved" class="first-solved">
                      <Trophy class="first-icon" />
                      <div>
                        <strong>{{ problem.firstSolved.participantName }}</strong>
                        <span>{{ problem.firstSolved.className || '参赛队伍' }}</span>
                      </div>
                    </div>
                    <span v-else class="muted">-</span>
                  </td>
                  <td>{{ problem.solved }}/{{ participantCount }}</td>
                  <td>{{ problem.rate }} %</td>
                </tr>
              </tbody>
            </table>
            <el-empty v-if="problemStats.length === 0" description="暂无题目" />
          </article>
        </template>

        <template v-else-if="activeView === 'submissions'">
          <article v-loading="submissionLoading" class="table-card submissions-card">
            <div class="filter-bar">
              <el-select v-model="submissionFilters.status" clearable placeholder="选择状态">
                <el-option label="通过" value="accepted" />
                <el-option label="未通过" value="failed" />
              </el-select>
              <el-select v-model="submissionFilters.problemId" clearable filterable placeholder="选择题目">
                <el-option
                  v-for="problem in problems"
                  :key="problem.id"
                  :label="`${problem.customId}. ${problem.title}`"
                  :value="problem.id"
                />
              </el-select>
              <el-input
                v-model="submissionFilters.userKeyword"
                clearable
                placeholder="输入用户、年级或班级"
                @keyup.enter="loadSubmissions"
              />
              <el-button type="primary" @click="loadSubmissions">搜索</el-button>
              <el-button :icon="Refresh" @click="resetSubmissionFilters">重置</el-button>
            </div>
            <table class="submission-table">
              <thead>
                <tr>
                  <th>用户</th>
                  <th>题目</th>
                  <th>提交时间</th>
                  <th>状态</th>
                  <th>得分</th>
                </tr>
              </thead>
              <tbody>
                <tr v-for="row in submissionRows" :key="row.id">
                  <td>{{ row.participantName }}</td>
                  <td>{{ row.problemTitle }}</td>
                  <td>{{ formatDateTime(row.submitTime) }}</td>
                  <td>
                    <span class="judge-status" :class="{ accepted: isAcceptedScore(row.score) }">{{ row.status }}</span>
                  </td>
                  <td>{{ row.score }}</td>
                </tr>
              </tbody>
            </table>
            <el-empty v-if="submissionRows.length === 0" description="暂无可展示的计分记录" />
          </article>
        </template>

        <template v-else>
          <article class="ranking-card">
            <div class="ranking-scroll">
              <table class="ranking-table">
                <thead>
                  <tr>
                    <th class="rank-col">排名</th>
                    <th class="rank-col">正式排名</th>
                    <th class="team-col">选手/队伍</th>
                    <th>解题数</th>
                    <th>总分</th>
                    <th>完成时间</th>
                    <th v-for="problem in problemStats" :key="problem.id">
                      <div>{{ problem.customId }}</div>
                      <small>{{ problem.solved }}/{{ participantCount }}</small>
                    </th>
                  </tr>
                </thead>
                <tbody>
                  <tr v-for="(row, index) in ranking" :key="row.participantId">
                    <td>{{ index + 1 }}</td>
                    <td>{{ index + 1 }}</td>
                    <td>
                      <div class="team-cell">
                        <User class="team-icon" />
                        <div>
                          <strong>{{ row.participantName }}</strong>
                          <span>{{ row.className || row.grade || '参赛队伍' }}</span>
                        </div>
                      </div>
                    </td>
                    <td>{{ row.problemScores?.filter(score => isAcceptedScore(score.score)).length || 0 }}</td>
                    <td>{{ row.totalScore }}/{{ totalScore }}</td>
                    <td>{{ formatFinishTime(row.finishTime) }}</td>
                    <td
                      v-for="problem in problems"
                      :key="problem.id"
                      class="score-cell"
                      :class="{
                        accepted: isAcceptedScore(findProblemScore(row, problem.id)?.score),
                        attempted: hasSubmissionScore(findProblemScore(row, problem.id)) && !isAcceptedScore(findProblemScore(row, problem.id)?.score)
                      }"
                    >
                      <template v-if="hasSubmissionScore(findProblemScore(row, problem.id))">
                        <strong>{{ findProblemScore(row, problem.id).score }}</strong>
                        <span>{{ formatDateTime(findProblemScore(row, problem.id).submitTime).slice(11) }}</span>
                      </template>
                      <span v-else class="score-empty">·</span>
                    </td>
                  </tr>
                </tbody>
              </table>
              <el-empty v-if="ranking.length === 0" description="暂无排名" />
            </div>
          </article>
        </template>
      </section>
    </div>
  </main>
</template>

<style scoped>
.contest-workbench {
  min-height: calc(100vh - var(--header-height));
  background: #f5f6f8;
  color: #111827;
}

.contest-topbar {
  height: 72px;
  display: grid;
  grid-template-columns: 190px minmax(0, 1fr) auto;
  align-items: center;
  gap: 24px;
  padding: 0 24px;
  border-bottom: 1px solid #e5e7eb;
  background: #fff;
  box-shadow: 0 1px 4px rgba(15, 23, 42, 0.06);
  box-sizing: border-box;
}

.brand-lockup {
  display: inline-flex;
  align-items: center;
  gap: 10px;
  border: 0;
  background: transparent;
  color: #27272a;
  font-size: 18px;
  font-weight: 800;
  cursor: pointer;
}

.brand-lockup img {
  width: 46px;
  height: 46px;
  object-fit: contain;
}

.contest-topbar h1 {
  min-width: 0;
  margin: 0;
  overflow: hidden;
  color: #0f172a;
  font-size: 26px;
  font-weight: 800;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.top-actions {
  display: flex;
  align-items: center;
  gap: 12px;
}

.contest-shell {
  display: grid;
  grid-template-columns: 88px minmax(0, 1fr);
  min-height: calc(100vh - 124px);
}

.contest-sidebar {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 10px;
  padding: 20px 12px;
  border-right: 1px solid #e5e7eb;
  background: #fff;
}

.side-nav-item {
  width: 64px;
  min-height: 66px;
  display: grid;
  place-items: center;
  gap: 4px;
  border: 0;
  border-radius: 8px;
  background: transparent;
  color: #6b7280;
  font-size: 16px;
  cursor: pointer;
}

.side-nav-item .el-icon {
  font-size: 26px;
}

.side-nav-item.active {
  background: #f0fdf4;
  color: #16a34a;
  font-weight: 800;
}

.side-nav-item.locked {
  cursor: not-allowed;
  opacity: 0.54;
}

.contest-stage {
  min-width: 0;
  padding: 22px;
}

.home-grid {
  max-width: 1460px;
  display: grid;
  grid-template-columns: minmax(420px, 1fr) 430px;
  gap: 22px;
  margin: 0 auto;
}

.title-card,
.info-card,
.timeline-card,
.entry-card,
.table-card,
.ranking-card {
  border: 1px solid #e5e7eb;
  border-radius: 8px;
  background: #fff;
  box-shadow: 0 2px 8px rgba(15, 23, 42, 0.06);
}

.title-card {
  min-height: 104px;
  padding: 30px 32px;
  background-image:
    linear-gradient(rgba(229, 231, 235, 0.38) 1px, transparent 1px),
    linear-gradient(90deg, rgba(229, 231, 235, 0.38) 1px, transparent 1px);
  background-size: 28px 28px;
}

.contest-name {
  color: #374151;
  font-size: 22px;
  font-weight: 700;
}

.title-card p {
  max-width: 720px;
  margin: 12px 0 0;
  color: #64748b;
  line-height: 1.7;
}

.home-aside {
  display: grid;
  gap: 18px;
}

.info-card,
.timeline-card,
.entry-card {
  padding: 20px;
}

.info-card h2,
.timeline-card h2,
.entry-card h2 {
  margin: 0 0 16px;
  color: #111827;
  font-size: 18px;
}

.info-row {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 16px;
  min-height: 36px;
  color: #111827;
  font-size: 16px;
}

.tag-list {
  display: flex;
  gap: 8px;
}

.status-card {
  min-height: 88px;
  display: grid;
  place-items: center;
  border: 1px solid #e5e7eb;
  border-radius: 8px;
  background: #fff;
  color: #ef4444;
  font-size: 24px;
  font-weight: 800;
  box-shadow: 0 2px 8px rgba(15, 23, 42, 0.06);
}

.status-card.running {
  color: #16a34a;
}

.status-card.waiting {
  color: #64748b;
}

.timeline-item {
  position: relative;
  display: grid;
  grid-template-columns: 22px 1fr;
  gap: 12px;
  padding-bottom: 26px;
}

.timeline-item::before {
  content: '';
  position: absolute;
  left: 8px;
  top: 18px;
  bottom: 0;
  width: 2px;
  background: #d1d5db;
}

.timeline-item:last-child {
  padding-bottom: 0;
}

.timeline-item:last-child::before {
  display: none;
}

.dot {
  width: 14px;
  height: 14px;
  margin-top: 3px;
  border: 3px solid #16a34a;
  border-radius: 50%;
  background: #fff;
  box-sizing: border-box;
}

.timeline-item.end .dot {
  border-color: #f43f5e;
}

.timeline-item strong {
  font-size: 16px;
  font-weight: 700;
}

.timeline-item p,
.entry-card p {
  margin: 6px 0 0;
  color: #64748b;
}

.entry-card {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 16px;
}

.account-form {
  width: 100%;
  display: grid;
  gap: 10px;
}

.table-card,
.ranking-card {
  min-height: calc(100vh - 168px);
  padding: 20px;
  overflow: hidden;
}

.problem-table,
.submission-table,
.ranking-table {
  width: 100%;
  border-collapse: collapse;
  table-layout: fixed;
}

.problem-table th,
.problem-table td,
.submission-table th,
.submission-table td,
.ranking-table th,
.ranking-table td {
  border-bottom: 1px solid #edf0f3;
  color: #111827;
  font-size: 16px;
  text-align: center;
}

.problem-table th,
.submission-table th,
.ranking-table th {
  height: 58px;
  background: #f8fafc;
  font-weight: 700;
}

.problem-table td,
.submission-table td {
  height: 74px;
}

.problem-table th:nth-child(1),
.problem-table td:nth-child(1) {
  width: 100px;
}

.problem-table th:nth-child(2),
.problem-table td:nth-child(2) {
  width: 42%;
  text-align: left;
}

.problem-link {
  border: 0;
  background: transparent;
  color: #111827;
  font-size: 18px;
  cursor: pointer;
}

.problem-link:hover {
  color: #16a34a;
}

.status-dot {
  width: 10px;
  height: 10px;
  display: inline-block;
  border: 2px solid #d1d5db;
  border-radius: 50%;
}

.status-dot.solved {
  border-color: #16a34a;
  background: #dcfce7;
}

.first-solved {
  display: inline-flex;
  align-items: center;
  gap: 10px;
  text-align: left;
}

.first-icon {
  width: 32px;
  color: #f59e0b;
}

.first-solved strong,
.team-cell strong {
  display: block;
  color: #111827;
  font-weight: 700;
}

.first-solved span,
.team-cell span,
.muted {
  display: block;
  color: #6b7280;
}

.filter-bar {
  display: grid;
  grid-template-columns: 180px 240px minmax(180px, 1fr) 110px 110px;
  gap: 14px;
  margin-bottom: 30px;
}

.judge-status {
  color: #ef4444;
  font-weight: 700;
}

.judge-status.accepted {
  color: #16a34a;
}

.ranking-card {
  padding: 0;
}

.ranking-scroll {
  max-height: calc(100vh - 168px);
  overflow: auto;
}

.ranking-table {
  min-width: 1180px;
}

.ranking-table th,
.ranking-table td {
  height: 72px;
  border-right: 1px solid #edf0f3;
}

.ranking-table thead th {
  position: sticky;
  top: 0;
  z-index: 2;
}

.ranking-table th small {
  display: block;
  margin-top: 4px;
  color: #475569;
  font-weight: 500;
}

.rank-col {
  width: 90px;
}

.team-col {
  width: 280px;
}

.team-cell {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 0 18px;
  text-align: left;
}

.team-icon {
  width: 34px;
  color: #16a34a;
}

.score-cell {
  min-width: 98px;
}

.score-cell.accepted {
  background: #55e25a;
}

.score-cell.attempted {
  background: #ef6b6d;
}

.score-cell strong,
.score-cell span {
  display: block;
}

.score-cell span {
  margin-top: 4px;
  font-size: 13px;
}

.score-empty {
  color: #111827;
  font-size: 22px;
}

@media (max-width: 1080px) {
  .contest-topbar {
    grid-template-columns: 1fr auto;
  }

  .brand-lockup {
    display: none;
  }

  .home-grid {
    grid-template-columns: 1fr;
  }

  .filter-bar {
    grid-template-columns: repeat(2, minmax(150px, 1fr));
  }
}

@media (max-width: 760px) {
  .contest-topbar {
    height: auto;
    grid-template-columns: 1fr;
    padding: 14px 16px;
  }

  .contest-topbar h1 {
    white-space: normal;
  }

  .contest-shell {
    grid-template-columns: 1fr;
  }

  .contest-sidebar {
    position: sticky;
    top: 0;
    z-index: 5;
    flex-direction: row;
    justify-content: space-around;
    padding: 10px;
    border-right: 0;
    border-bottom: 1px solid #e5e7eb;
  }

  .side-nav-item {
    width: 72px;
    min-height: 54px;
    font-size: 14px;
  }

  .contest-stage {
    padding: 14px;
  }

  .title-card {
    padding: 22px;
  }

  .entry-card {
    align-items: stretch;
    flex-direction: column;
  }

  .table-card {
    overflow-x: auto;
  }

  .problem-table,
  .submission-table {
    min-width: 860px;
  }

  .filter-bar {
    grid-template-columns: 1fr;
  }
}
</style>
