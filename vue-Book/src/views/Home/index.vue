<script setup>
import HomeClassical from './components/HomeClassical.vue';
import HomeSearch from './components/HomeSearch.vue';
import HomeGroup from './components/HomeGroup.vue';


</script>
<template>
  <!-- 搜索区域 - 居中放大设计 -->
  <HomeSearch/>
  <!-- 筛选区域 -->
  <HomeGroup/>
  <!-- 经典推荐 -->
  <HomeClassical/>
</template>

<style scoped lang="scss">
/* 确保在大屏幕上最多显示4列 */
@media (min-width: 1200px) {
  .el-col-xl-6 {
    width: 25%;
  }
}
</style>
