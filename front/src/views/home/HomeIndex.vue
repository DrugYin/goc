<script setup>
import { ref } from 'vue'
import { Search } from '@element-plus/icons-vue'

const difficulties = ref(['1', '2', '3', '4', '5'])
const searchStr = ref('')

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
              v-model="searchStr"
              style="width: 240px"
              size="large"
              placeholder="请输入题目名称或题目编号"
              :suffix-icon="Search"
          />
        </div>
        <div class="check-group">
          <el-checkbox-group v-model="difficulties">
            <el-checkbox label="难度1" value="1" size="large" />
            <el-checkbox label="难度2" value="2" size="large" />
            <el-checkbox label="难度3" value="3" size="large" />
            <el-checkbox label="难度4" value="4" size="large" />
            <el-checkbox label="难度5" value="5" size="large" />
          </el-checkbox-group>
        </div>
        <div class="search-btn">
          <el-button type="primary" round :icon="Search" size="large">搜索</el-button>
        </div>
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