<script setup>
import { computed, onMounted, ref } from 'vue'
import { Medal, Refresh, Trophy, UserFilled } from '@element-plus/icons-vue'
import { problemApis } from '@/api/problem'
import { buildRankingRows } from '@/utils/rankingBoard'

const loading = ref(false)
const rawRows = ref([])

const rankingRows = computed(() => buildRankingRows(rawRows.value))
const champion = computed(() => rankingRows.value[0])
const totalCompleted = computed(() => rankingRows.value.reduce((sum, row) => sum + row.completedCount, 0))

const loadRanking = async () => {
  loading.value = true
  try {
    const res = await problemApis.getRanking({ limit: 50 })
    rawRows.value = res.data || []
  } finally {
    loading.value = false
  }
}

onMounted(loadRanking)
</script>

<template>
  <main v-loading="loading" class="ranking-page">
    <section class="ranking-hero">
      <div>
        <p>GoC Ranking</p>
        <h1>排行榜</h1>
        <span>按全站累计完成题数排名，普通练习满分通过计为完成。</span>
      </div>
      <el-button :icon="Refresh" round @click="loadRanking">刷新</el-button>
    </section>

    <section class="summary-band">
      <article class="summary-item champion">
        <span><el-icon><Trophy /></el-icon>当前榜首</span>
        <strong>{{ champion?.displayName || '暂无记录' }}</strong>
        <small>{{ champion ? `${champion.completedCount} 题` : '完成第一题后登上榜单' }}</small>
      </article>
      <article class="summary-item">
        <span><el-icon><UserFilled /></el-icon>上榜用户</span>
        <strong>{{ rankingRows.length }}</strong>
        <small>TOP 50</small>
      </article>
      <article class="summary-item">
        <span><el-icon><Medal /></el-icon>累计完成</span>
        <strong>{{ totalCompleted }}</strong>
        <small>题次</small>
      </article>
    </section>

    <section class="ranking-table-shell">
      <el-table :data="rankingRows" class="ranking-table" empty-text="暂无完成记录">
        <el-table-column label="排名" width="110" align="center">
          <template #default="{ row }">
            <span class="rank-badge" :class="`rank-${row.rank}`">{{ row.rank }}</span>
          </template>
        </el-table-column>
        <el-table-column label="用户">
          <template #default="{ row }">
            <div class="user-cell">
              <span>{{ row.displayName.slice(0, 1).toUpperCase() }}</span>
              <div>
                <strong>{{ row.displayName }}</strong>
                <small>{{ row.username || '匿名用户' }}</small>
              </div>
            </div>
          </template>
        </el-table-column>
        <el-table-column label="完成题数" width="160" align="center">
          <template #default="{ row }">
            <strong class="completed-count">{{ row.completedCount }}</strong>
          </template>
        </el-table-column>
        <el-table-column label="最后完成时间" prop="lastCompletedText" min-width="190" />
      </el-table>
    </section>
  </main>
</template>

<style scoped>
.ranking-page {
  min-height: calc(100vh - var(--header-height));
  padding: 28px clamp(16px, 5vw, 80px) 46px;
  background: #f5f7fb;
  color: #1f2937;
  box-sizing: border-box;
}

.ranking-hero {
  display: flex;
  align-items: flex-end;
  justify-content: space-between;
  gap: 18px;
  margin: 0 auto 18px;
}

.ranking-hero p {
  margin: 0 0 5px;
  color: #0f8f60;
  font-size: 12px;
  font-weight: 800;
  letter-spacing: 0.08em;
  text-transform: uppercase;
}

.ranking-hero h1 {
  margin: 0;
  font-size: 34px;
  line-height: 1.2;
}

.ranking-hero span {
  display: block;
  margin-top: 8px;
  color: #667085;
}

.summary-band {
  display: grid;
  grid-template-columns: minmax(260px, 1.35fr) repeat(2, minmax(180px, 0.8fr));
  gap: 14px;
  margin-bottom: 18px;
}

.summary-item {
  min-height: 128px;
  display: grid;
  align-content: center;
  gap: 8px;
  padding: 20px;
  border: 1px solid #e1e7ef;
  border-radius: 8px;
  background: #fff;
  box-shadow: 0 8px 24px rgba(15, 23, 42, 0.06);
}

.summary-item span {
  display: inline-flex;
  align-items: center;
  gap: 6px;
  color: #667085;
  font-weight: 700;
}

.summary-item strong {
  color: #111827;
  font-size: 30px;
  line-height: 1.1;
}

.summary-item small {
  color: #0f766e;
  font-weight: 700;
}

.summary-item.champion {
  background:
    linear-gradient(135deg, rgba(255, 255, 255, 0.94), rgba(255, 249, 235, 0.92)),
    repeating-linear-gradient(90deg, rgba(245, 158, 11, 0.11) 0, rgba(245, 158, 11, 0.11) 1px, transparent 1px, transparent 28px);
}

.ranking-table-shell {
  padding: 18px;
  border: 1px solid #e1e7ef;
  border-radius: 8px;
  background: #fff;
  box-shadow: 0 8px 24px rgba(15, 23, 42, 0.06);
}

.ranking-table {
  width: 100%;
}

.rank-badge {
  width: 34px;
  height: 34px;
  display: inline-grid;
  place-items: center;
  border-radius: 50%;
  background: #eef2f7;
  color: #344054;
  font-weight: 800;
}

.rank-badge.rank-1 {
  background: #f6c343;
  color: #fff;
}

.rank-badge.rank-2 {
  background: #aeb7c4;
  color: #fff;
}

.rank-badge.rank-3 {
  background: #d6a06d;
  color: #fff;
}

.user-cell {
  display: flex;
  align-items: center;
  gap: 12px;
  min-width: 0;
}

.user-cell > span {
  width: 40px;
  height: 40px;
  flex: 0 0 auto;
  display: grid;
  place-items: center;
  border-radius: 8px;
  background: #e8f7ee;
  color: #15803d;
  font-weight: 900;
}

.user-cell strong,
.user-cell small {
  display: block;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.user-cell strong {
  color: #111827;
  font-size: 16px;
}

.user-cell small {
  max-width: 360px;
  color: #667085;
}

.completed-count {
  color: #0f766e;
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

  .ranking-table-shell {
    overflow-x: auto;
  }

  .ranking-table {
    min-width: 720px;
  }
}
</style>
