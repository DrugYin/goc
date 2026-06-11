<script setup>
import { computed, onMounted, reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { Download, Edit, Key, Plus, Refresh, Upload } from '@element-plus/icons-vue'
import { adminApis } from '@/api/admin'
import { problemApis } from '@/api/problem'

const contests = ref([])
const problems = ref([])
const accounts = ref([])
const importRows = ref([])
const loading = ref(false)
const problemOptionsLoading = ref(false)
const problemOptionsLoaded = ref(false)
const problemOptionsPage = ref(0)
const problemOptionsTotal = ref(0)
const problemOptionsLoadedCount = ref(0)
const problemSearchKeyword = ref('')
const dialogVisible = ref(false)
const accountDrawerVisible = ref(false)
const activeContest = ref(null)
const uploadRef = ref(null)

const form = reactive({
  id: null,
  title: '',
  description: '',
  type: 'PUBLIC',
  timeRange: [],
  status: 1,
  problemIds: []
})

const accountContestTitle = computed(() => activeContest.value?.title || '比赛账号')

const PROBLEM_SELECT_PAGE_SIZE = 100
let problemOptionsRequestId = 0

const hasMoreProblemOptions = computed(() => {
  return problemOptionsLoaded.value && problemOptionsLoadedCount.value < problemOptionsTotal.value
})

const mergeProblemOptions = (nextOptions, append = false) => {
  const optionMap = new Map()
  if (append) {
    for (const problem of problems.value) {
      optionMap.set(problem.id, problem)
    }
  }
  for (const problem of nextOptions) {
    optionMap.set(problem.id, problem)
  }
  problems.value = Array.from(optionMap.values())
}

const ensureSelectedProblemOptions = (problemIds = []) => {
  const existingIds = new Set(problems.value.map(problem => problem.id))
  const missingOptions = problemIds
    .filter(id => !existingIds.has(id))
    .map(id => ({
      id,
      customId: id,
      title: `题目 #${id}`
    }))
  if (missingOptions.length) {
    problems.value = [...missingOptions, ...problems.value]
  }
}

const loadProblemOptions = async ({ page = 1, keyword = problemSearchKeyword.value, append = false } = {}) => {
  if (problemOptionsLoading.value) return
  const requestId = ++problemOptionsRequestId
  problemOptionsLoading.value = true
  try {
    const params = {
      page,
      pageSize: PROBLEM_SELECT_PAGE_SIZE
    }
    if (keyword) {
      params.searchStr = keyword
    }
    const res = await problemApis.getProblemList(params)
    if (requestId !== problemOptionsRequestId) return
    const pageData = res.data?.data || []
    problemOptionsTotal.value = res.data?.total || 0
    problemOptionsPage.value = page
    problemOptionsLoadedCount.value = append
      ? problemOptionsLoadedCount.value + pageData.length
      : pageData.length
    problemOptionsLoaded.value = true
    mergeProblemOptions(pageData, append)
    ensureSelectedProblemOptions(form.problemIds)
  } finally {
    if (requestId === problemOptionsRequestId) {
      problemOptionsLoading.value = false
    }
  }
}

const loadData = async () => {
  loading.value = true
  try {
    const contestRes = await adminApis.getContests()
    contests.value = contestRes.data || []
  } finally {
    loading.value = false
  }
}

const handleProblemSelectVisible = async (visible) => {
  if (visible && !problemOptionsLoaded.value) {
    await loadProblemOptions({ page: 1 })
  }
}

const handleProblemSearch = async (query) => {
  problemSearchKeyword.value = query.trim()
  problemOptionsLoaded.value = false
  problemOptionsPage.value = 0
  problemOptionsLoadedCount.value = 0
  await loadProblemOptions({ page: 1, keyword: problemSearchKeyword.value })
}

const loadMoreProblemOptions = async () => {
  if (!hasMoreProblemOptions.value || problemOptionsLoading.value) return
  await loadProblemOptions({
    page: problemOptionsPage.value + 1,
    keyword: problemSearchKeyword.value,
    append: true
  })
}

const handleProblemPopupScroll = () => {
  const dropdown = document.querySelector('.problem-select-popper .el-select-dropdown__wrap, .problem-select-popper .el-scrollbar__wrap')
  if (!dropdown) return
  if (dropdown.scrollTop + dropdown.clientHeight >= dropdown.scrollHeight - 16) {
    loadMoreProblemOptions()
  }
}

const resetForm = () => {
  form.id = null
  form.title = ''
  form.description = ''
  form.type = 'PUBLIC'
  form.timeRange = []
  form.status = 1
  form.problemIds = []
}

const openCreateDialog = () => {
  resetForm()
  dialogVisible.value = true
}

const openEditDialog = (row) => {
  form.id = row.id
  form.title = row.title
  form.description = row.description || ''
  form.type = row.type
  form.timeRange = [row.startTime, row.endTime]
  form.status = row.status
  form.problemIds = row.problemIds || []
  ensureSelectedProblemOptions(form.problemIds)
  dialogVisible.value = true
}

const saveContest = async () => {
  if (!form.title?.trim()) {
    ElMessage.warning('请输入比赛标题')
    return
  }
  if (!form.timeRange?.length) {
    ElMessage.warning('请选择比赛时间')
    return
  }
  if (!form.problemIds?.length) {
    ElMessage.warning('请至少选择一道比赛题目')
    return
  }
  const payload = {
    title: form.title.trim(),
    description: form.description?.trim() || '',
    type: form.type,
    startTime: form.timeRange[0],
    endTime: form.timeRange[1],
    status: form.status,
    problemIds: form.problemIds
  }
  try {
    if (form.id) {
      await adminApis.updateContest(form.id, payload)
    } else {
      await adminApis.createContest(payload)
    }
    ElMessage.success('比赛已保存')
    dialogVisible.value = false
    await loadData()
  } catch {
    // 请求拦截器已展示具体错误，这里避免开发环境未捕获异常红屏。
  }
}

const openAccounts = async (row) => {
  activeContest.value = row
  importRows.value = []
  const res = await adminApis.getContestAccounts(row.id)
  accounts.value = res.data || []
  accountDrawerVisible.value = true
}

const importAccounts = async (option) => {
  if (!activeContest.value) return
  const res = await adminApis.importContestAccounts(activeContest.value.id, option.file)
  importRows.value = res.data?.accounts || []
  const accountRes = await adminApis.getContestAccounts(activeContest.value.id)
  accounts.value = accountRes.data || []
  ElMessage.success(`已导入 ${res.data?.imported || 0} 个比赛账号`)
  uploadRef.value?.clearFiles()
}

const resetAccountPassword = async (row) => {
  const res = await adminApis.resetContestAccountPassword(activeContest.value.id, row.id)
  importRows.value = [res.data]
  const accountRes = await adminApis.getContestAccounts(activeContest.value.id)
  accounts.value = accountRes.data || []
  ElMessage.success('密码已重置，请及时下载或记录新密码')
}

const downloadImportRows = () => {
  if (!importRows.value.length) {
    ElMessage.warning('暂无可下载的账号密码')
    return
  }
  const header = ['姓名', '年级', '班级', '账号', '密码']
  const lines = importRows.value.map(row => [
    row.realName,
    row.grade,
    row.className,
    row.username,
    row.plainPassword
  ].map(value => `"${String(value || '').replaceAll('"', '""')}"`).join(','))
  const blob = new Blob([[header.join(','), ...lines].join('\n')], { type: 'text/csv;charset=utf-8' })
  const url = URL.createObjectURL(blob)
  const link = document.createElement('a')
  link.href = url
  link.download = `${activeContest.value?.title || 'contest'}-accounts.csv`
  link.click()
  URL.revokeObjectURL(url)
}

onMounted(loadData)
</script>

<template>
  <section class="admin-page">
    <div class="page-head">
      <h2>比赛管理</h2>
      <div class="head-actions">
        <el-button :icon="Refresh" @click="loadData">刷新</el-button>
        <el-button type="primary" :icon="Plus" @click="openCreateDialog">新建比赛</el-button>
      </div>
    </div>

    <el-table v-loading="loading" :data="contests" border>
      <el-table-column prop="id" label="ID" width="70" />
      <el-table-column prop="title" label="标题" min-width="160" />
      <el-table-column label="类型" width="100">
        <template #default="{ row }">
          <el-tag :type="row.type === 'PUBLIC' ? 'success' : 'primary'">
            {{ row.type === 'PUBLIC' ? '公开赛' : '账号赛' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="startTime" label="开始时间" min-width="170" />
      <el-table-column prop="endTime" label="结束时间" min-width="170" />
      <el-table-column label="题目数" width="90">
        <template #default="{ row }">{{ row.problemIds?.length || 0 }}</template>
      </el-table-column>
      <el-table-column label="状态" width="90">
        <template #default="{ row }">
          <el-tag :type="row.status === 1 ? 'success' : 'info'">{{ row.status === 1 ? '启用' : '禁用' }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="230">
        <template #default="{ row }">
          <el-button link type="primary" :icon="Edit" @click="openEditDialog(row)">编辑</el-button>
          <el-button
            v-if="row.type === 'ACCOUNT'"
            link
            type="primary"
            :icon="Upload"
            @click="openAccounts(row)"
          >
            账号
          </el-button>
        </template>
      </el-table-column>
    </el-table>

    <el-dialog v-model="dialogVisible" :title="form.id ? '编辑比赛' : '新建比赛'" width="720px">
      <el-form label-width="90px">
        <el-form-item label="标题">
          <el-input v-model="form.title" placeholder="请输入比赛标题" />
        </el-form-item>
        <el-form-item label="说明">
          <el-input v-model="form.description" type="textarea" :rows="3" placeholder="请输入比赛说明" />
        </el-form-item>
        <el-form-item label="类型">
          <el-radio-group v-model="form.type">
            <el-radio-button label="PUBLIC">公开赛</el-radio-button>
            <el-radio-button label="ACCOUNT">账号赛</el-radio-button>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="时间">
          <el-date-picker
            v-model="form.timeRange"
            type="datetimerange"
            start-placeholder="开始时间"
            end-placeholder="结束时间"
            value-format="YYYY-MM-DDTHH:mm:ss"
          />
        </el-form-item>
        <el-form-item label="状态">
          <el-switch v-model="form.status" :active-value="1" :inactive-value="0" />
        </el-form-item>
        <el-form-item label="题目">
          <el-select
            v-model="form.problemIds"
            multiple
            filterable
            remote
            reserve-keyword
            collapse-tags
            collapse-tags-tooltip
            placeholder="请输入题号或标题搜索"
            popper-class="problem-select-popper"
            :remote-method="handleProblemSearch"
            :loading="problemOptionsLoading"
            @visible-change="handleProblemSelectVisible"
            @popup-scroll="handleProblemPopupScroll"
          >
            <el-option
              v-for="problem in problems"
              :key="problem.id"
              :label="`${problem.customId} ${problem.title}`"
              :value="problem.id"
            />
            <template #footer>
              <div class="problem-select-footer">
                <el-button
                  v-if="hasMoreProblemOptions"
                  link
                  type="primary"
                  :loading="problemOptionsLoading"
                  @click.stop="loadMoreProblemOptions"
                >
                  加载更多题目
                </el-button>
                <span v-else-if="problemOptionsLoaded">已加载全部题目</span>
                <span v-else>展开后加载题目</span>
              </div>
            </template>
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="saveContest">保存</el-button>
      </template>
    </el-dialog>

    <el-drawer v-model="accountDrawerVisible" :title="accountContestTitle" size="720px">
      <div class="drawer-tools">
        <el-upload
          ref="uploadRef"
          :show-file-list="false"
          accept=".csv,.xlsx"
          :http-request="importAccounts"
        >
          <el-button type="primary" :icon="Upload">导入 CSV/xlsx</el-button>
        </el-upload>
        <el-button :icon="Download" @click="downloadImportRows">下载本次账号密码</el-button>
        <span class="tip">模板字段：姓名、年级、班级、账号、密码；账号或密码为空时自动生成。</span>
      </div>

      <el-table v-if="importRows.length" :data="importRows" border class="import-result">
        <el-table-column prop="realName" label="姓名" />
        <el-table-column prop="grade" label="年级" />
        <el-table-column prop="className" label="班级" />
        <el-table-column prop="username" label="账号" />
        <el-table-column prop="plainPassword" label="初始密码" />
      </el-table>

      <el-table :data="accounts" border>
        <el-table-column prop="realName" label="姓名" />
        <el-table-column prop="grade" label="年级" />
        <el-table-column prop="className" label="班级" />
        <el-table-column prop="username" label="账号" />
        <el-table-column label="状态" width="90">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'info'">{{ row.status === 1 ? '启用' : '禁用' }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="110">
          <template #default="{ row }">
            <el-button link type="primary" :icon="Key" @click="resetAccountPassword(row)">重置密码</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-drawer>
  </section>
</template>

<style scoped>
.head-actions {
  display: flex;
  gap: 8px;
}
.drawer-tools {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 14px;
}
.tip {
  color: #667085;
  font-size: 13px;
}
.import-result {
  margin-bottom: 18px;
}
.problem-select-footer {
  display: flex;
  justify-content: center;
  padding: 6px 12px;
  color: #909399;
  font-size: 13px;
}
</style>
