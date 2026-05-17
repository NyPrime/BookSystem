<script setup>
//定义props
defineProps({
  title: {
    type: String,
    default: ''
  },
  subTitle: {
    type: String,
    default: ''
  }
})

</script>


<template>
  <!-- 标题区域 - 可通过插槽自定义 -->
  <div class="section-header">
    <h2 class="section-title">{{ title }}</h2>
  </div>
  <slot/>
</template>

<style lang='scss'>

/* 与主界面风格统一的标题区域样式 */
.section-header {
  margin-bottom: 30px; /* 与主界面内容间距一致 */
  padding-left: 10px; /* 为标题左侧装饰线预留空间 */
}

.section-title {
  font-size: 24px;
  font-weight: 500;
  color: #333;
  margin: 0;
  position: relative; /* 用于定位装饰线 */

  /* 左侧蓝色装饰线 - 与主界面标题风格统一 */
  &::before {
    content: '';
    position: absolute;
    left: -10px;
    top: 5px;
    bottom: 5px;
    width: 4px;
    background-color: #165DFF; /* 主界面主题蓝色 */
    border-radius: 2px;
  }
}

/* 小屏幕适配 */
@media (max-width: 768px) {
  .section-title {
    font-size: 20px; /* 响应式调整字体大小 */
  }
}

</style>