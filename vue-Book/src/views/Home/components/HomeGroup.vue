<script setup>

</script>

<template>
<div class="filter-bar">
      <div class="container">
        <el-row :gutter="20" class="filter-row">
          <el-col :span="12" class="filter-options">
            <el-select placeholder="全部分类" class="filter-select">
              <el-option label="全部" value=""></el-option>
              <el-option label="社会科学类" value="social"></el-option>
              <el-option label="自然科学与工程技术" value="science"></el-option>
              <el-option label="应用技术" value="applied"></el-option>
              <el-option label="文学" value="literature"></el-option>
            </el-select>
            
            <el-select placeholder="排序方式" class="filter-select">
              <el-option label="默认排序" value="default"></el-option>
              <el-option label="价格从低到高" value="price-asc"></el-option>
              <el-option label="价格从高到低" value="price-desc"></el-option>
              <el-option label="最新上架" value="newest"></el-option>
            </el-select>
            
            <el-select placeholder="出版时间" class="filter-select">
              <el-option label="全部时间" value=""></el-option>
              <el-option label="近一年" value="1y"></el-option>
              <el-option label="近三年" value="3y"></el-option>
              <el-option label="近五年" value="5y"></el-option>
            </el-select>
          </el-col>
          
          <el-col :span="12" class="view-options">
            <div class="view-controls">
              <button class="view-btn active"><i class="iconfont icon-grid"></i> 网格视图</button>
              <button class="view-btn"><i class="iconfont icon-list"></i> 列表视图</button>
            </div>
          </el-col>
        </el-row>
      </div>
    </div>
</template>

<style scoped lang="scss">
// 筛选栏样式
.filter-bar {
  background-color: #fff;
  padding: 15px 0;
  border-bottom: 1px solid #f0f0f0;
  
  .filter-row {
    align-items: center;
  }
  
  .filter-options {
    display: flex;
    gap: 15px;
    flex-wrap: wrap;
  }
  
  .filter-select {
    width: 160px;
    
    :deep(.el-input__inner) {
      height: 36px;
    }
  }
  
  .view-options {
    display: flex;
    justify-content: flex-end;
  }
  
  .view-controls {
    display: flex;
    gap: 10px;
  }
  
  .view-btn {
    background: none;
    border: 1px solid #e5e5e5;
    padding: 5px 12px;
    border-radius: 4px;
    display: flex;
    align-items: center;
    gap: 5px;
    cursor: pointer;
    transition: all 0.2s;
    
    &.active {
      background-color: #f5f7fa;
      border-color: #165DFF;
      color: #165DFF;
    }
    
    &:hover:not(.active) {
      border-color: #165DFF;
      color: #165DFF;
    }
  }
}
</style>