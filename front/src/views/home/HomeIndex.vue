<script setup>
import {reactive, ref} from 'vue'
import { Search } from '@element-plus/icons-vue'
import { problemApis } from '@/api/problem'

const formRef = reactive({
  page: 1,
  pageSize: 20,
  total: 0,
  difficulties: ['1', '2', '3', '4', '5'],
  searchStr: ''
})

const problemList = ref([])

const getList = async () => {
  problemApis.getProblemList(formRef).then(res => {
    problemList.value = res.result.data
    formRef.total = res.total
    console.log('problemList', problemList.value)
  })
}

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
            <el-checkbox label="难度1" value="1" size="large" />
            <el-checkbox label="难度2" value="2" size="large" />
            <el-checkbox label="难度3" value="3" size="large" />
            <el-checkbox label="难度4" value="4" size="large" />
            <el-checkbox label="难度5" value="5" size="large" />
          </el-checkbox-group>
        </div>
        <div class="search-btn">
          <el-button
              type="primary"
              round :icon="Search"
              size="large"
              @click="getList">
            搜索
          </el-button>
        </div>
      </div>
      <div>
        <el-table :data="problemList">
          <el-table-column label="题目编号" prop="customId" />
          <el-table-column label="题目名称" prop="title" />
          <el-table-column label="难度" prop="difficulty" />
        </el-table>
        <el-pagination
            v-model:current-page="formRef.page"
            v-model:page-size="formRef.pageSize"
            v-model:total="formRef.total"
            background layout="prev, pager, next"
            style="margin: 8px auto"
            @current-change="getList"
        />
      </div>
    </div>
  </div>
</template>

<style scoped>
.main {
  display: flex;
  flex-direction: column;
  height: 100%;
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
  padding: 0 0;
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
</style>