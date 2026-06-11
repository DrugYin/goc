<script setup>
import { computed, onMounted, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ArrowLeft, Refresh, Trophy, User } from '@element-plus/icons-vue'
import { contestApis } from '@/api/contest'
import { formatDateTime } from '@/utils/format'

const route = useRoute()
const router = useRouter()
const contestId = computed(() => Number(route.params.id))
const contest = ref(null)
const problems = ref([])
const ranking = ref([])
const loading = ref(false)

const contestTitle = computed(() => contest.value?.title || '竞赛外榜')
const participantCount = computed(() => ranking.value.length)
const totalScore = computed(() => problems.value.length * 100)
const champion = computed(() => ranking.value[0])

const problemStats = computed(() => {
  return problems.value.map((problem) => {
    const solved = ranking.value
      .map((row) => findProblemScore(row, problem.id))
      .filter((score) => isAcceptedScore(score?.score))
      .length
    return {
      ...problem,
      solved
    }
  })
})

const loadRanking = async () => {
  loading.value = true
  try {
    const [contestRes, problemRes, rankingRes] = await Promise.all([
      contestApis.getContest(contestId.value),
      contestApis.getContestProblems(contestId.value),
      contestApis.getRanking(contestId.value)
    ])
    contest.value = contestRes.data
    problems.value = problemRes.data || []
    ranking.value = rankingRes.data || []
  } finally {
    loading.value = false
  }
}

const findProblemScore = (row, problemId) => {
  return row.problemScores?.find((item) => item.problemId === problemId)
}

const isAcceptedScore = (score) => Number(score || 0) >= 100

const hasSubmissionScore = (score) => Boolean(score?.submitTime)

const formatFinishTime = (value) => value ? formatDateTime(value) : '-'

onMounted(loadRanking)
</script>

<template>
  <main v-loading="loading" class="public-ranking-page">
    <section class="ranking-hero">
      <div>
        <div class="eyebrow">GoC Contest Board</div>
        <h1>{{ contestTitle }}</h1>
        <p>{{ contest?.description || '公开竞赛排行榜，无需登录即可查看当前排名。' }}</p>
      </div>
      <div class="hero-actions">
        <el-button :icon="ArrowLeft" @click="router.push({ name: 'ContestList' })">返回比赛</el-button>
        <el-button :icon="Refresh" type="primary" @click="loadRanking">刷新</el-button>
      </div>
    </section>

    <section class="summary-band">
      <article class="summary-card champion">
        <span><el-icon><Trophy /></el-icon>当前榜首</span>
        <strong>{{ champion?.participantName || '暂无记录' }}</strong>
        <small>{{ champion ? `${champion.totalScore}/${totalScore} 分` : '等待第一位参赛者提交' }}</small>
      </article>
      <article class="summary-card">
        <span>参赛人数</span>
        <strong>{{ participantCount }}</strong>
        <small>已报名或已导入账号</small>
      </article>
      <article class="summary-card">
        <span>题目数量</span>
        <strong>{{ problems.length }}</strong>
        <small>总分 {{ totalScore }}</small>
      </article>
    </section>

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
  </main>
</template>

<style scoped>
.public-ranking-page {
  min-height: calc(100vh - var(--header-height));
  padding: 28px clamp(16px, 5vw, 72px) 44px;
  background: #f5f7fb;
  color: #111827;
  box-sizing: border-box;
}

.ranking-hero {
  display: flex;
  align-items: flex-end;
  justify-content: space-between;
  gap: 18px;
  margin-bottom: 18px;
}

.eyebrow {
  color: #0f766e;
  font-size: 12px;
  font-weight: 800;
  letter-spacing: 0.08em;
  text-transform: uppercase;
}

.ranking-hero h1 {
  margin: 6px 0;
  color: #1f2937;
  font-size: 34px;
  line-height: 1.2;
}

.ranking-hero p {
  margin: 0;
  color: #667085;
}

.hero-actions {
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
  justify-content: flex-end;
}

.summary-band {
  display: grid;
  grid-template-columns: minmax(260px, 1.25fr) repeat(2, minmax(180px, 0.8fr));
  gap: 14px;
  margin-bottom: 18px;
}

.summary-card {
  min-height: 120px;
  display: grid;
  align-content: center;
  gap: 8px;
  padding: 20px;
  border: 1px solid #e1e7ef;
  border-radius: 8px;
  background: #fff;
  box-shadow: 0 8px 24px rgba(15, 23, 42, 0.06);
}

.summary-card span {
  display: inline-flex;
  align-items: center;
  gap: 6px;
  color: #667085;
  font-weight: 700;
}

.summary-card strong {
  color: #111827;
  font-size: 30px;
  line-height: 1.1;
}

.summary-card small {
  color: #0f766e;
  font-weight: 700;
}

.summary-card.champion {
  background:
    linear-gradient(135deg, rgba(255, 255, 255, 0.94), rgba(255, 249, 235, 0.92)),
    repeating-linear-gradient(90deg, rgba(245, 158, 11, 0.11) 0, rgba(245, 158, 11, 0.11) 1px, transparent 1px, transparent 28px);
}

.ranking-card {
  min-height: 520px;
  overflow: hidden;
  border: 1px solid #e5e7eb;
  border-radius: 8px;
  background: #fff;
  box-shadow: 0 8px 24px rgba(15, 23, 42, 0.06);
}

.ranking-scroll {
  overflow: auto;
}

.ranking-table {
  width: 100%;
  min-width: 1180px;
  border-collapse: collapse;
  table-layout: fixed;
}

.ranking-table th,
.ranking-table td {
  height: 72px;
  border-right: 1px solid #edf0f3;
  border-bottom: 1px solid #edf0f3;
  color: #111827;
  font-size: 16px;
  text-align: center;
}

.ranking-table th {
  position: sticky;
  top: 0;
  z-index: 2;
  height: 58px;
  background: #f8fafc;
  font-weight: 700;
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

.team-cell strong,
.team-cell span {
  display: block;
}

.team-cell strong {
  color: #111827;
  font-weight: 700;
}

.team-cell span {
  color: #6b7280;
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

@media (max-width: 860px) {
  .ranking-hero {
    align-items: flex-start;
    flex-direction: column;
  }

  .summary-band {
    grid-template-columns: 1fr;
  }
}
</style>
