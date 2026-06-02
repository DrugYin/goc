<script setup>
import {reactive, ref, onMounted} from 'vue'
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
    name: 'home',
    query: buildProblemListQuery(formRef)
  })
}

const getList = async () => {
  try {
    syncListQuery()
    const res = await problemApis.getProblemList(formRef)
    
    // 根据后端实际返回的数据结构调整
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

// 处理题目点击事件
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

// 页面加载时自动获取数据
onMounted(() => {
  getList()
})

</script>

<template>
  <div class="main">
    <div class="header">
      <h2>
        题目列表
      </h2>
    </div>
    <div class="content">
      <div class="filter">
        <div class="input-box">
          <el-input
              v-model="formRef.searchStr"
              style="width: 240px"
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
        <div class="search-btn">
          <el-button
              type="primary"
              round :icon="Search"
              size="large"
              @click="handleSearch">
            搜索
          </el-button>
        </div>
        <div class="random-btn">
          <el-button
              type="primary"
              round
              size="large"
              @click="getRandomProblem"
          >
            随机跳题
          </el-button>
        </div>
      </div>
      <div class="table-container">
        <div style="flex: 1; overflow: auto;">
          <el-table :data="problemList" style="width: 100%; height: 100%;">
            <el-table-column label="题目编号" prop="customId" />
            <el-table-column label="题目名称">
              <template #default="{ row }">
                <el-button
                  type="primary" 
                  link
                  @click="handleProblemClick(row)"
                >
                  {{ row.title }}
                </el-button>
              </template>
            </el-table-column>
            <el-table-column label="难度" prop="difficulty" />
          </el-table>
        </div>
        <div style="flex-shrink: 0;">
          <el-pagination
              v-model:current-page="formRef.page"
              v-model:page-size="formRef.pageSize"
              :total="formRef.total"
              :page-sizes="[20, 40, 60, 80, 100]"
              :layout="'total, sizes, prev, pager, next, jumper'"
              background
              size="large"
              style="margin: 8px auto"
              @current-change="getList"
              @size-change="handleSizeChange"
          />
        </div>
      </div>
    </div>
  </div>
</template>

<style scoped>
.main {
  display: flex;
  flex-direction: column;
  height: 100vh; /* 使用视口高度 */
  margin: 0;
  padding: 0;
}

.header {
  display: flex;
  justify-content: center;
  align-items: center;
}

.content {
  display: flex;
  flex-direction: column;
  flex: 1;
  padding: 0;
  margin: 0;
  height: 100%;
}

.filter {
  display: flex;
  align-items: center;
  gap: 40px;
  border: 1px solid #dcdfe6;
  border-radius: 4px;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);
  padding: 20px;
  margin: 0 0 20px 0;
}
.input-box {
  padding: 0 0 0 60px;
}
.check-group {
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
}
.table-container {
  display: flex;
  flex-direction: column;
  height: 100%;
  padding: 0 100px 0 100px;
}
</style>
