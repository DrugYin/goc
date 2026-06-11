<script setup>
import { computed, onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import { Monitor, Timer, Trophy } from '@element-plus/icons-vue'
import { contestApis } from '@/api/contest'

const router = useRouter()
const contests = ref([])
const loading = ref(false)

const loadContests = async () => {
  loading.value = true
  try {
    const res = await contestApis.getContests()
    contests.value = res.data || []
  } finally {
    loading.value = false
  }
}

const contestStatus = (contest) => {
  const now = Date.now()
  const start = new Date(contest.startTime).getTime()
  const end = new Date(contest.endTime).getTime()
  if (now < start) return { label: '未开始', type: 'info' }
  if (now > end) return { label: '已结束', type: 'warning' }
  return { label: '进行中', type: 'success' }
}

const sortedContests = computed(() => contests.value)

const openContest = (contest) => {
  router.push({ name: 'ContestDetail', params: { id: contest.id } })
}

const openContestRanking = (contest) => {
  router.push({ name: 'ContestPublicRanking', params: { id: contest.id } })
}

onMounted(loadContests)
</script>

<template>
  <main class="contest-page">
    <section class="contest-head">
      <div>
        <div class="eyebrow">GoC Contest</div>
        <h1>比赛</h1>
        <p>参加公开比赛，或使用管理员发放的比赛账号进入账号赛。</p>
      </div>
      <el-button :icon="Timer" @click="loadContests">刷新</el-button>
    </section>

    <el-empty v-if="!loading && sortedContests.length === 0" description="暂无比赛" />

    <section v-loading="loading" class="contest-grid">
      <article
        v-for="contest in sortedContests"
        :key="contest.id"
        class="contest-card"
        @click="openContest(contest)"
      >
        <div class="card-top">
          <el-tag :type="contest.type === 'PUBLIC' ? 'success' : 'primary'">
            {{ contest.type === 'PUBLIC' ? '公开赛' : '账号赛' }}
          </el-tag>
          <el-tag :type="contestStatus(contest).type">{{ contestStatus(contest).label }}</el-tag>
        </div>
        <h2><el-icon><Trophy /></el-icon>{{ contest.title }}</h2>
        <p>{{ contest.description || '暂无比赛说明' }}</p>
        <div class="time-line">
          {{ contest.startTime?.replace('T', ' ') }} 至 {{ contest.endTime?.replace('T', ' ') }}
        </div>
        <div class="card-actions">
          <el-button type="success" round :icon="Monitor" @click.stop="openContestRanking(contest)">外榜</el-button>
        </div>
      </article>
    </section>
  </main>
</template>

<style scoped>
.contest-page {
  min-height: calc(100vh - var(--header-height));
  padding: 28px clamp(16px, 5vw, 72px);
  background: #f5f7fb;
}
.contest-head {
  display: flex;
  align-items: flex-end;
  justify-content: space-between;
  gap: 16px;
  margin-bottom: 20px;
}
.eyebrow {
  font-size: 12px;
  font-weight: 700;
  letter-spacing: 0.08em;
  color: #0f766e;
  text-transform: uppercase;
}
h1 {
  margin: 4px 0;
  font-size: 32px;
  color: #1f2937;
}
.contest-head p {
  margin: 0;
  color: #667085;
}
.contest-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(280px, 1fr));
  gap: 16px;
}
.contest-card {
  min-height: 190px;
  padding: 18px;
  border: 1px solid #d9e2ec;
  border-radius: 8px;
  background: #fff;
  cursor: pointer;
  transition: transform 0.18s ease, box-shadow 0.18s ease;
}
.contest-card:hover {
  transform: translateY(-2px);
  box-shadow: 0 12px 28px rgba(31, 41, 55, 0.12);
}
.card-top {
  display: flex;
  gap: 8px;
  justify-content: space-between;
}
.contest-card h2 {
  display: flex;
  align-items: center;
  gap: 8px;
  margin: 18px 0 10px;
  font-size: 20px;
  color: #111827;
}
.contest-card p {
  min-height: 44px;
  margin: 0 0 16px;
  color: #475467;
  line-height: 1.5;
}
.time-line {
  font-size: 13px;
  color: #667085;
}
.card-actions {
  display: flex;
  justify-content: flex-end;
  margin-top: 18px;
}
@media (max-width: 700px) {
  .contest-head {
    align-items: flex-start;
    flex-direction: column;
  }
}
</style>
