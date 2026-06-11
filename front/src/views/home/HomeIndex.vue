<script setup>
import { computed, onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import {
  Calendar,
  Histogram,
  Monitor,
  Refresh,
  Search,
  Trophy
} from '@element-plus/icons-vue'
import { contestApis } from '@/api/contest'
import { problemApis } from '@/api/problem'
import { isLoggedIn } from '@/utils/auth'
import {
  buildContestCards,
  buildHeatmapCells,
  buildHeatmapStats,
  buildMonthLabels,
  buildWeekDays,
  formatDateTime
} from '@/utils/homeDashboard'

const router = useRouter()
const loading = ref(false)
const contests = ref([])
const dailyProblemData = ref(null)
const dailyRankingRows = ref([])
const heatmap = ref(null)

const weekDays = computed(() => buildWeekDays())

const contestCards = computed(() => {
  return buildContestCards(contests.value).slice(0, 3)
})

const dailyProblem = computed(() => {
  const problem = dailyProblemData.value
  if (problem) {
    return {
      id: problem.id,
      title: `${problem.customId || 'GoC'}.${problem.title || '每日练习'}`
    }
  }
  return {
    id: null,
    title: '每日一题'
  }
})

const heatmapCells = computed(() => buildHeatmapCells(heatmap.value?.days || []))
const heatmapMonthLabels = computed(() => buildMonthLabels(heatmapCells.value))
const stats = computed(() => buildHeatmapStats(heatmap.value || {}))

const formatDailyCompletedTime = (value) => formatDateTime(value).slice(5, 16)

const loadDashboard = async () => {
  loading.value = true
  try {
    const [contestRes, dailyRes, heatmapRes] = await Promise.allSettled([
      contestApis.getContests(),
      problemApis.getDailyProblem(),
      isLoggedIn.value ? problemApis.getScoreHeatmap({ days: 112 }) : Promise.resolve(null)
    ])

    if (contestRes.status === 'fulfilled') {
      contests.value = contestRes.value.data || []
    }
    if (dailyRes.status === 'fulfilled') {
      dailyProblemData.value = dailyRes.value.data || null
    }
    if (heatmapRes?.status === 'fulfilled' && heatmapRes.value) {
      heatmap.value = heatmapRes.value.data || null
    } else {
      heatmap.value = null
    }

    if (dailyProblemData.value) {
      const { date, id } = dailyProblemData.value
      const dailyRankingRes = await problemApis.getDailyRanking({ date, problemId: id, limit: 8 })
        .catch(() => null)
      if (dailyRankingRes) {
        dailyRankingRows.value = dailyRankingRes.data || []
      }
    }
  } finally {
    loading.value = false
  }
}

const openContest = (contest) => {
  if (typeof contest.id === 'number') {
    router.push({ name: 'ContestDetail', params: { id: contest.id } })
    return
  }
  router.push({ name: 'ContestList' })
}

const openContestRanking = (contest) => {
  if (typeof contest.id === 'number') {
    router.push({ name: 'ContestPublicRanking', params: { id: contest.id } })
    return
  }
  router.push({ name: 'ContestList' })
}

const openDailyProblem = () => {
  if (dailyProblem.value.id) {
    router.push({
      name: 'ProblemPractice',
      params: { id: dailyProblem.value.id },
      query: { title: dailyProblem.value.title }
    })
    return
  }
  router.push({ name: 'ProblemList' })
}

const openRandomProblem = async () => {
  const res = await problemApis.getRandomProblem()
  router.push({ name: 'ProblemPractice', params: { id: res.data.id } })
}

onMounted(loadDashboard)
</script>

<template>
  <main v-loading="loading" class="home-page">
    <div class="home-shell">
      <section class="hero-panel">
        <div class="hero-copy">
          <p>GoC Online Judge</p>
          <h1>开始练习</h1>
          <div class="hero-actions">
            <el-button type="primary" :icon="Search" round @click="router.push({ name: 'ProblemList' })">
              进入题库
            </el-button>
            <el-button :icon="Refresh" round @click="openRandomProblem">随机练习</el-button>
          </div>
        </div>
        <div class="hero-visual" aria-hidden="true">
          <img src="@/assets/logo.png" alt="" />
          <div class="visual-title">CREATIVE</div>
          <div class="visual-grid">
            <span v-for="item in 36" :key="item"></span>
          </div>
        </div>
      </section>

      <section class="main-column">
        <div class="section-head">
          <div>
            <h2><el-icon><Trophy /></el-icon>近期竞赛</h2>
            <p>快来参加竞赛，提升实力吧～</p>
          </div>
          <el-button text @click="router.push({ name: 'ContestList' })">更多竞赛 &gt;&gt;</el-button>
        </div>

        <article
          v-for="contest in contestCards"
          :key="contest.id"
          class="contest-row"
          @click="openContest(contest)"
        >
          <div class="contest-logo">
            <Trophy />
            <span>acm</span>
          </div>
          <div class="contest-info">
            <div class="contest-title">
              <h3>{{ contest.title }}</h3>
              <el-tag type="success">{{ contest.typeLabel }}</el-tag>
              <el-tag>{{ contest.description || '线上赛' }}</el-tag>
            </div>
            <p>开始时间: {{ contest.startText }}</p>
            <p>结束时间: {{ contest.endText }}</p>
            <p>比赛时长: {{ contest.durationText }}</p>
          </div>
          <el-tag class="status-ribbon" :type="contest.status.tone">{{ contest.status.label }}</el-tag>
          <el-button class="contest-action" type="success" round :icon="Monitor" @click.stop="openContestRanking(contest)">外榜</el-button>
        </article>
        <section v-if="contestCards.length === 0" class="contest-empty">
          <el-empty description="暂无近期竞赛" />
        </section>
      </section>

      <aside class="side-column">
        <section class="daily-panel">
          <div class="week-strip">
            <button
              v-for="day in weekDays"
              :key="day.label"
              class="day-pill"
              :class="{ active: day.active }"
              type="button"
            >
              <span>{{ day.label }}</span>
              <strong>{{ day.day }}</strong>
            </button>
          </div>

          <button class="daily-problem" type="button" @click="openDailyProblem">
            <span><el-icon><Calendar /></el-icon>每日一题</span>
            <strong>{{ dailyProblem.title }}</strong>
          </button>

          <template v-if="isLoggedIn">
            <div class="stat-grid">
              <div v-for="item in stats" :key="item.label" class="stat-item">
                <span>{{ item.label }}</span>
                <strong>{{ item.value }}</strong>
                <small>{{ item.unit }}</small>
              </div>
            </div>

            <div class="activity-grid" aria-label="练习热力图">
              <span
                v-for="cell in heatmapCells"
                :key="cell.date"
                :title="`${cell.date}：提交 ${cell.submitCount} 次，通过 ${cell.completedCount} 次`"
                :class="[`level-${cell.level}`, { today: cell.isToday }]"
              ></span>
            </div>
            <div class="month-row">
              <span
                v-for="item in heatmapMonthLabels"
                :key="`${item.label}-${item.index}`"
                :style="{ gridColumnStart: item.index + 1 }"
              >{{ item.label }}</span>
            </div>
          </template>
        </section>

        <section class="ranking-panel">
          <h2><el-icon><Histogram /></el-icon>每日一题排行榜</h2>
          <div class="ranking-head">
            <span>排名</span>
            <span>用户</span>
            <span>完成时间</span>
          </div>
          <div v-for="row in dailyRankingRows" :key="row.rank" class="ranking-row">
            <strong :class="`rank-${row.rank}`">{{ row.rank }}</strong>
            <span>{{ row.displayName }}</span>
            <span>{{ formatDailyCompletedTime(row.completedAt) }}</span>
          </div>
          <el-empty v-if="dailyRankingRows.length === 0" description="今日暂无满分记录" />
          <el-button class="ranking-more" text @click="openDailyProblem">去挑战今日题 &gt;&gt;</el-button>
        </section>
      </aside>
    </div>
  </main>
</template>

<style scoped>
.home-page {
  min-height: calc(100vh - var(--header-height));
  background: #f6f7fb;
  color: #20242a;
}

.home-shell {
  width: min(1380px, calc(100% - 32px));
  display: grid;
  grid-template-columns: minmax(0, 1fr) 360px;
  grid-template-areas:
    "hero side"
    "main side";
  gap: 18px;
  margin: 0 auto;
  padding: 20px 0 40px;
}

.hero-panel {
  grid-area: hero;
  min-height: 315px;
  display: grid;
  grid-template-columns: minmax(280px, 0.9fr) minmax(320px, 1.1fr);
  overflow: hidden;
  border: 1px solid #e3e7ed;
  border-radius: 8px;
  background:
    linear-gradient(135deg, rgba(255, 255, 255, 0.96), rgba(250, 253, 250, 0.9)),
    repeating-linear-gradient(90deg, rgba(31, 41, 55, 0.05) 0, rgba(31, 41, 55, 0.05) 1px, transparent 1px, transparent 28px);
  box-shadow: 0 10px 28px rgba(15, 23, 42, 0.08);
}

.hero-copy {
  display: flex;
  flex-direction: column;
  justify-content: center;
  padding: clamp(28px, 4vw, 52px);
}

.hero-copy p {
  margin: 0 0 12px;
  color: #13975e;
  font-weight: 800;
  letter-spacing: 0.08em;
  text-transform: uppercase;
}

.hero-copy h1 {
  max-width: 520px;
  margin: 0;
  color: #18222f;
  font-size: clamp(30px, 4vw, 48px);
  line-height: 1.18;
  letter-spacing: 0;
}

.hero-actions {
  display: flex;
  flex-wrap: wrap;
  gap: 12px;
  margin-top: 28px;
}

.hero-visual {
  position: relative;
  display: grid;
  place-items: center;
  min-height: 315px;
  background:
    linear-gradient(0deg, rgba(21, 128, 61, 0.08), rgba(21, 128, 61, 0.08)),
    linear-gradient(135deg, #dff5e9, #f6fff9 50%, #eaf1ff);
}

.hero-visual img {
  width: clamp(126px, 16vw, 190px);
  height: clamp(126px, 16vw, 190px);
  object-fit: contain;
  filter: drop-shadow(0 18px 24px rgba(20, 83, 45, 0.18));
}

.visual-title {
  position: absolute;
  left: 34px;
  bottom: 30px;
  color: rgba(20, 83, 45, 0.18);
  font-size: clamp(36px, 7vw, 86px);
  font-weight: 900;
  letter-spacing: 0;
}

.visual-grid {
  position: absolute;
  right: 28px;
  top: 28px;
  width: 150px;
  display: grid;
  grid-template-columns: repeat(6, 1fr);
  gap: 5px;
}

.visual-grid span {
  aspect-ratio: 1;
  border: 1px solid rgba(20, 83, 45, 0.12);
  background: rgba(255, 255, 255, 0.42);
}

.main-column {
  grid-area: main;
  min-width: 0;
}

.side-column {
  grid-area: side;
  display: grid;
  align-content: start;
  gap: 18px;
}

.section-head {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
  margin: 0 0 12px;
}

.section-head h2,
.ranking-panel h2 {
  display: flex;
  align-items: center;
  gap: 8px;
  margin: 0;
  color: #252a31;
  font-size: 22px;
}

.section-head h2 .el-icon,
.ranking-panel h2 .el-icon {
  color: #f5a400;
}

.section-head p {
  margin: 4px 0 0;
  color: #8a93a3;
}

.contest-row,
.daily-panel,
.ranking-panel {
  border: 1px solid #e5e7eb;
  border-radius: 8px;
  background: #fff;
  box-shadow: 0 8px 24px rgba(15, 23, 42, 0.06);
}

.contest-row {
  position: relative;
  display: grid;
  grid-template-columns: 128px minmax(0, 1fr) auto;
  align-items: center;
  gap: 22px;
  min-height: 140px;
  margin-bottom: 12px;
  padding: 20px 28px;
  overflow: hidden;
  cursor: pointer;
  transition: transform 0.18s ease, box-shadow 0.18s ease;
}

.contest-empty {
  display: grid;
  place-items: center;
  min-height: 180px;
  border: 1px solid #e5e7eb;
  border-radius: 8px;
  background: #fff;
  box-shadow: 0 8px 24px rgba(15, 23, 42, 0.06);
}

.contest-row:hover {
  transform: translateY(-2px);
  box-shadow: 0 14px 32px rgba(15, 23, 42, 0.1);
}

.contest-logo {
  display: grid;
  place-items: center;
  gap: 4px;
  color: #3279c5;
  font-weight: 900;
}

.contest-logo svg {
  width: 58px;
  height: 58px;
  color: #f2b52c;
}

.contest-title {
  display: flex;
  align-items: center;
  flex-wrap: wrap;
  gap: 8px;
  margin-bottom: 10px;
}

.contest-title h3 {
  margin: 0;
  color: #303641;
  font-size: 20px;
  font-weight: 700;
}

.contest-info p {
  margin: 4px 0;
  color: #3f4651;
  font-size: 16px;
}

.status-ribbon {
  position: absolute;
  top: 14px;
  right: -28px;
  width: 104px;
  justify-content: center;
  transform: rotate(45deg);
}

.contest-action {
  min-width: 104px;
}

.daily-panel,
.ranking-panel {
  padding: 20px;
}

.week-strip {
  display: grid;
  grid-template-columns: repeat(7, 1fr);
  gap: 8px;
  margin-bottom: 20px;
}

.day-pill {
  min-height: 58px;
  display: grid;
  place-items: center;
  gap: 4px;
  border: 0;
  border-radius: 6px;
  background: transparent;
  color: #a2a9b5;
  font-size: 14px;
}

.day-pill strong {
  color: #7b8491;
  font-size: 18px;
}

.day-pill.active {
  background: #eef0f3;
  color: #303641;
  font-weight: 800;
}

.daily-problem {
  width: 100%;
  display: grid;
  gap: 12px;
  padding: 16px;
  border: 0;
  border-radius: 8px;
  background: #f1f2f4;
  color: #20242a;
  text-align: left;
  cursor: pointer;
}

.daily-problem span {
  display: inline-flex;
  align-items: center;
  gap: 6px;
  color: #15995e;
  font-weight: 800;
}

.daily-problem strong {
  overflow: hidden;
  font-size: 17px;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.stat-grid {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 8px;
  margin: 18px 0 12px;
  padding-top: 14px;
  border-top: 1px solid #edf0f3;
}

.stat-item {
  display: grid;
  place-items: center;
  color: #8a93a3;
}

.stat-item strong {
  margin-top: 4px;
  color: #303641;
  font-size: 21px;
}

.stat-item small {
  color: #8a93a3;
  font-size: 13px;
}

.activity-grid {
  display: grid;
  grid-template-columns: repeat(16, 1fr);
  gap: 2px;
  margin-top: 10px;
}

.activity-grid span {
  aspect-ratio: 1;
  border: 1px solid #cfd4dc;
  background: #eceff3;
}

.activity-grid span.level-1 {
  background: #ddfbe6;
}

.activity-grid span.level-2 {
  background: #9fe6b7;
}

.activity-grid span.level-3 {
  background: #32c36c;
}

.activity-grid span.today {
  border-color: #0f8f60;
  box-shadow: 0 0 0 1px #0f8f60;
}

.month-row {
  display: grid;
  grid-template-columns: repeat(16, 1fr);
  gap: 2px;
  margin-top: 8px;
  color: #b2b8c5;
  font-weight: 700;
  font-size: 12px;
}

.month-row span {
  white-space: nowrap;
}

.ranking-panel h2 {
  margin-bottom: 18px;
  color: #ff9d2f;
}

.ranking-head,
.ranking-row {
  display: grid;
  grid-template-columns: 64px minmax(0, 1fr) 92px;
  align-items: center;
  gap: 10px;
  min-height: 38px;
}

.ranking-head {
  color: #8a93a3;
}

.ranking-row {
  color: #4b5563;
  font-size: 16px;
}

.ranking-row span {
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.ranking-row strong {
  color: #1f2937;
  font-size: 20px;
}

.ranking-row .rank-1,
.ranking-row .rank-2,
.ranking-row .rank-3 {
  width: 30px;
  height: 30px;
  display: grid;
  place-items: center;
  border-radius: 50%;
  color: #fff;
  font-size: 16px;
}

.ranking-row .rank-1 {
  background: #f6c343;
}

.ranking-row .rank-2 {
  background: #aeb7c4;
}

.ranking-row .rank-3 {
  background: #d6a06d;
}

.ranking-more {
  width: 100%;
  margin-top: 10px;
}

@media (max-width: 1080px) {
  .home-shell {
    grid-template-columns: 1fr;
    grid-template-areas:
      "hero"
      "side"
      "main";
  }

  .side-column {
    grid-template-columns: repeat(2, minmax(0, 1fr));
  }
}

@media (max-width: 760px) {
  .home-shell {
    width: min(100% - 20px, 1380px);
  }

  .hero-panel,
  .contest-row,
  .side-column {
    grid-template-columns: 1fr;
  }

  .hero-panel {
    min-height: 0;
  }

  .hero-visual {
    min-height: 220px;
  }

  .contest-row {
    align-items: flex-start;
  }

  .contest-action {
    width: fit-content;
  }
}
</style>
