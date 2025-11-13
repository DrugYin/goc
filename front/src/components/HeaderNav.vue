<script setup>
import { useRouter } from 'vue-router'

const router = useRouter()

</script>

<template>
  <div class="main">
    <div class="logo" @click="router.push({name: 'home'})">
      <span>题目列表</span>
    </div>
  </div>
</template>

<style scoped>
 .main {
   display: flex;
   align-items: center;
   justify-content: space-between;
   padding: 0 16px;
   height: 50px;
   background-color: #fff;
   box-shadow: 0 2px 4px 0 rgba(0, 0, 0, 0.1);
 }
 .logo {
   display: flex;
   align-items: center;
   cursor: pointer;
 }
</style>