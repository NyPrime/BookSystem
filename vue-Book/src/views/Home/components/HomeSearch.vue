<script setup>
</script>


<template>
    <!-- 搜索区域 - 居中放大设计 -->
    <div class="search-section">
      <div class="container">
        <div class="search-container">
          <h2 class="search-title">发现好书，开启阅读之旅</h2>
            <el-input 
                placeholder="搜索书籍、作者或主题..." 
                class="main-search-input"
            >
                <template #prefix>
                    <i class="iconfont icon-search"></i>
                </template>
                <template #suffix>
                <button class="search-btn">
                    <i class="iconfont icon-search"></i> 搜索
                </button>
                </template>
            </el-input>
          <div class="hot-tags">
            <span class="tag-title">热门搜索:</span>
            <el-tag type="info" effect="plain">Python编程</el-tag>
            <el-tag type="info" effect="plain">三体</el-tag>
            <el-tag type="info" effect="plain">人类简史</el-tag>
            <el-tag type="info" effect="plain">机器学习</el-tag>
            <el-tag type="info" effect="plain">心理学</el-tag>
          </div>
        </div>
      </div>
    </div>
</template>

<style scoped lang="scss">
// 搜索区域整体容器
.search-section {
  background-color: #fff;
  padding: 60px 0;
  text-align: center;

  // 搜索内容居中容器
  .search-container {
    max-width: 800px;
    margin: 0 auto;
    padding: 0 20px;
    position: relative; // 为搜索按钮绝对定位提供参考
  }

  // 搜索标题
  .search-title {
    font-size: 28px;
    color: #333;
    margin-bottom: 25px;
    font-weight: 500;
  }

  // 主搜索输入框容器
  .main-search-input {
    width: 100%;
    height: 60px;
    font-size: 18px;
    border-radius: 27px;
    padding: 0 20px 0 45px;

    // 输入框前缀图标（搜索图标）
    :deep(.el-input__prefix) {
      left: 18px;
      top: 50%;
      transform: translateY(-50%);

      .icon-search {
        font-size: 22px;
        color: #999;
      }
    }

    // 输入框本体样式
    :deep(.el-input__inner) {
      height: 54px;
      line-height: 54px;
      font-size: 16px;
      border-radius: 27px;
      border: 1px solid #e5e5e5;
      box-shadow: 0 2px 8px rgba(0, 0, 0, 0.05);
      padding-right: 120px; // 为右侧按钮预留空间

      &:focus {
        border-color: #165DFF;
        box-shadow: 0 0 0 2px rgba(22, 93, 255, 0.1);
        outline: none;
      }
    }

    // 搜索按钮样式（关键补充）
    .search-btn {
      position: absolute;
      right: 25px; // 相对于容器右侧的距离
      top: 50%;
      transform: translateY(-50%); // 垂直居中
      background-color: #165DFF; // 主题蓝背景
      color: white; // 白色文字
      border: none;
      border-radius: 22px; // 圆角与输入框呼应
      padding: 8px 20px; // 内边距
      display: flex;
      align-items: center;
      gap: 5px; // 图标与文字间距
      cursor: pointer; // 手型指针
      font-size: 15px;
      transition: background-color 0.2s; // 悬停过渡

      // 按钮悬停效果
      &:hover {
        background-color: #0E42D2; // 深色主题蓝
      }

      // 按钮内图标样式
      .icon-search {
        font-size: 16px;
      }
    }
  }

  // 热门搜索标签区域
  .hot-tags {
    margin-top: 20px;
    display: flex;
    align-items: center;
    justify-content: center;
    flex-wrap: wrap;
    gap: 10px;

    .tag-title {
      color: #999;
      font-size: 14px;
    }

    :deep(.el-tag) {
      font-size: 14px;
      padding: 4px 12px;
      cursor: pointer;

      &:hover {
        color: #165DFF;
        border-color: #165DFF;
      }
    }
  }
}
</style>