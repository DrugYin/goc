<script setup>
import { reactive, ref, onMounted } from 'vue'
import { Search } from '@element-plus/icons-vue'
import { useRoute, useRouter } from 'vue-router'
import { problemApis } from '@/api/problem'
import { buildProblemListQuery, normalizeProblemListQuery } from '@/utils/problemListState'

const route = useRoute()
const router = useRouter()
const initialState = normalizeProblemListQuery(route.query)

const formRef = reactive({
  page: initialState.page,
  pageSize: initialState.pageSize,
  total: 0,
  difficulties: initialState.difficulties,
  searchStr: initialState.searchStr
})

const problemList = ref([])

const syncListQuery = () => {
  router.replace({
    name: 'ProblemList',
    query: buildProblemListQuery(formRef)
  })
}

const getList = async () => {
  try {
    syncListQuery()
    const res = await problemApis.getProblemList(formRef)

    problemList.value = res.data.data || []
    formRef.total = res.data.total || 0
  } catch (error) {
    console.error('获取题目列表失败:', error)
  }
}

const handleSizeChange = (newSize) => {
  formRef.pageSize = newSize
  formRef.page = 1
  getList()
}

const handleSearch = () => {
  formRef.page = 1
  getList()
}

const handleProblemClick = (problem) => {
  router.push({
    name: 'ProblemPractice',
    params: { id: problem.id },
    query: {
      ...buildProblemListQuery(formRef),
      title: problem.title,
      customId: problem.customId
    }
  })
}

const getRandomProblem = () => {
  problemApis.getRandomProblem().then(res => {
    router.push({
      name: 'ProblemPractice',
      params: { id: res.data.id },
      query: buildProblemListQuery(formRef)
    })
  })
}

onMounted(() => {
  getList()
})
</script>

<template>
  <div class="problem-page">
    <div class="page-head">
      <div>
        <p>Problem Library</p>
        <h1>题库</h1>
      </div>
    </div>

    <div class="filter">
      <div class="input-box">
        <el-input
          v-model="formRef.searchStr"
          size="large"
          placeholder="请输入题目名称或题目编号"
          :suffix-icon="Search"
        />
      </div>
      <div class="check-group">
        <el-checkbox-group v-model="formRef.difficulties">
          <el-checkbox label="难度1" :value="1" size="large" />
          <el-checkbox label="难度2" :value="2" size="large" />
          <el-checkbox label="难度3" :value="3" size="large" />
          <el-checkbox label="难度4" :value="4" size="large" />
          <el-checkbox label="难度5" :value="5" size="large" />
        </el-checkbox-group>
      </div>
      <el-button type="primary" round :icon="Search" size="large" @click="handleSearch">
        搜索
      </el-button>
      <el-button type="primary" round size="large" @click="getRandomProblem">
        随机跳题
      </el-button>
    </div>

    <section class="table-shell">
      <el-table :data="problemList" style="width: 100%">
        <el-table-column label="题目编号" prop="customId" width="160" />
        <el-table-column label="题目名称">
          <template #default="{ row }">
            <el-button type="primary" link @click="handleProblemClick(row)">
              {{ row.title }}
            </el-button>
          </template>
        </el-table-column>
        <el-table-column label="难度" prop="difficulty" width="120" />
      </el-table>
      <el-pagination
        v-model:current-page="formRef.page"
        v-model:page-size="formRef.pageSize"
        :total="formRef.total"
        :page-sizes="[20, 40, 60, 80, 100]"
        layout="total, sizes, prev, pager, next, jumper"
        background
        size="large"
        @current-change="getList"
        @size-change="handleSizeChange"
      />
    </section>
  </div>
</template>

<style scoped>
.problem-page {
  min-height: calc(100vh - var(--header-height));
  padding: 28px clamp(16px, 5vw, 80px);
  background: #f5f7fb;
  box-sizing: border-box;
}

.page-head {
  display: flex;
  align-items: flex-end;
  justify-content: space-between;
  gap: 16px;
  margin-bottom: 20px;
}

.page-head p {
  margin: 0 0 4px;
  color: #15995e;
  font-size: 12px;
  font-weight: 800;
  letter-spacing: 0.08em;
  text-transform: uppercase;
}

.page-head h1 {
  margin: 0;
  color: #1f2937;
  font-size: 32px;
}

.filter {
  display: grid;
  grid-template-columns: minmax(220px, 320px) minmax(260px, 1fr) auto auto;
  align-items: center;
  gap: 22px;
  margin-bottom: 18px;
  padding: 18px;
  border: 1px solid #e5e7eb;
  border-radius: 8px;
  background: #fff;
  box-shadow: 0 8px 24px rgba(15, 23, 42, 0.06);
}

.check-group {
  min-width: 0;
}

.table-shell {
  display: grid;
  gap: 16px;
  padding: 18px;
  border: 1px solid #e5e7eb;
  border-radius: 8px;
  background: #fff;
  box-shadow: 0 8px 24px rgba(15, 23, 42, 0.06);
}

.table-shell :deep(.el-pagination) {
  justify-content: flex-end;
}

@media (max-width: 900px) {
  .filter {
    grid-template-columns: 1fr;
  }

  .page-head {
    align-items: flex-start;
    flex-direction: column;
  }
}
</style>
