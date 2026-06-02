<script setup>
import { computed, onMounted, reactive, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { ArrowLeft, Key, Trophy } from '@element-plus/icons-vue'
import { contestApis } from '@/api/contest'
import { authState, isLoggedIn } from '@/utils/auth'
import { getContestSession, getContestToken, setContestSession } from '@/utils/contestAuth'

const route = useRoute()
const router = useRouter()
const contestId = computed(() => Number(route.params.id))
const contest = ref(null)
const problems = ref([])
const ranking = ref([])
const loading = ref(false)
const loginForm = reactive({ username: '', password: '' })

const contestToken = computed(() => getContestToken(contestId.value))
const contestSession = computed(() => getContestSession(contestId.value))
const isAccountContest = computed(() => contest.value?.type === 'ACCOUNT')
const canEnter = computed(() => isAccountContest.value ? Boolean(contestToken.value) : isLoggedIn.value)

const statusText = computed(() => {
  if (!contest.value) return ''
  const now = Date.now()
  const start = new Date(contest.value.startTime).getTime()
  const end = new Date(contest.value.endTime).getTime()
  if (now < start) return '未开始'
  if (now > end) return '已结束'
  return '进行中'
})

const loadDetail = async () => {
  loading.value = true
  try {
    const [contestRes, problemRes, rankingRes] = await Promise.all([
      contestApis.getContest(contestId.value),
      contestApis.getContestProblems(contestId.value),
      contestApis.getRanking(contestId.value, contestToken.value)
    ])
    contest.value = contestRes.data
    problems.value = problemRes.data || []
    ranking.value = rankingRes.data || []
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

onMounted(loadDetail)
</script>

<template>
  <main v-loading="loading" class="contest-detail">
    <div class="detail-head">
      <el-button :icon="ArrowLeft" text @click="router.push({ name: 'ContestList' })">返回比赛</el-button>
      <div class="head-main">
        <el-tag>{{ contest?.type === 'PUBLIC' ? '公开赛' : '账号赛' }}</el-tag>
        <el-tag type="success">{{ statusText }}</el-tag>
        <h1>{{ contest?.title }}</h1>
        <p>{{ contest?.description || '暂无比赛说明' }}</p>
        <div class="time-line">{{ contest?.startTime?.replace('T', ' ') }} 至 {{ contest?.endTime?.replace('T', ' ') }}</div>
      </div>
      <div class="join-panel">
        <template v-if="contest?.type === 'PUBLIC'">
          <div class="identity">当前用户：{{ authState.user?.nickname || authState.user?.username || '未登录' }}</div>
          <el-button type="primary" :icon="Trophy" @click="joinPublicContest">
            {{ isLoggedIn ? '加入/进入比赛' : '登录后参加' }}
          </el-button>
        </template>
        <template v-else>
          <div v-if="contestSession" class="identity">比赛账号：{{ contestSession.realName }}</div>
          <el-form v-else class="account-form" @submit.prevent>
            <el-input v-model="loginForm.username" placeholder="比赛账号" />
            <el-input v-model="loginForm.password" type="password" show-password placeholder="密码" />
            <el-button type="primary" :icon="Key" @click="loginContestAccount">登录比赛账号</el-button>
          </el-form>
        </template>
      </div>
    </div>

    <section class="content-grid">
      <div class="problem-panel">
        <div class="section-title">比赛题目</div>
        <el-table :data="problems" border>
          <el-table-column prop="customId" label="编号" width="110" />
          <el-table-column label="题目">
            <template #default="{ row }">
              <el-button link type="primary" @click="openProblem(row)">{{ row.title }}</el-button>
            </template>
          </el-table-column>
          <el-table-column prop="difficulty" label="难度" width="90" />
        </el-table>
      </div>

      <div class="ranking-panel">
        <div class="section-title">排行榜</div>
        <el-table :data="ranking" border>
          <el-table-column type="index" label="排名" width="70" />
          <el-table-column prop="participantName" label="姓名" min-width="110" />
          <el-table-column prop="grade" label="年级" width="100" />
          <el-table-column prop="className" label="班级" width="100" />
          <el-table-column prop="totalScore" label="总分" width="90" />
          <el-table-column
            v-for="problem in problems"
            :key="problem.id"
            :label="problem.customId"
            width="86"
          >
            <template #default="{ row }">
              {{ row.problemScores?.find(item => item.problemId === problem.id)?.score ?? 0 }}
            </template>
          </el-table-column>
        </el-table>
      </div>
    </section>
  </main>
</template>

<style scoped>
.contest-detail {
  min-height: calc(100vh - 52px);
  padding: 22px;
  background: #f5f7fb;
}
.detail-head {
  display: grid;
  grid-template-columns: auto minmax(0, 1fr) 300px;
  gap: 18px;
  align-items: start;
  padding: 18px;
  margin-bottom: 18px;
  border: 1px solid #d9e2ec;
  border-radius: 8px;
  background: #fff;
}
.head-main h1 {
  margin: 12px 0 8px;
  font-size: 28px;
}
.head-main p,
.time-line,
.identity {
  color: #667085;
}
.join-panel {
  display: grid;
  gap: 10px;
}
.account-form {
  display: grid;
  gap: 10px;
}
.content-grid {
  display: grid;
  grid-template-columns: minmax(320px, 0.8fr) minmax(420px, 1.2fr);
  gap: 18px;
}
.problem-panel,
.ranking-panel {
  min-width: 0;
  padding: 16px;
  border: 1px solid #d9e2ec;
  border-radius: 8px;
  background: #fff;
}
.section-title {
  margin-bottom: 12px;
  font-weight: 700;
  color: #1f2937;
}
@media (max-width: 980px) {
  .detail-head,
  .content-grid {
    grid-template-columns: 1fr;
  }
}
</style>
