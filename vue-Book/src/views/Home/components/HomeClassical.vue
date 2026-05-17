<script setup>
import { onMounted } from 'vue';
import { useBookStore } from '@/stores/bookStore';
import { useCartStore } from '@/stores/cartStore'; // 导入购物车Store
import { useUserStore } from '@/stores/userStore'; // 导入用户Store
import HomePanel from './HomePanel.vue';
import { ElMessage } from 'element-plus'; // 导入提示组件（如果cartStore未包含）

// 初始化Store实例
const bookStore = useBookStore();
const cartStore = useCartStore(); // 实例化购物车Store
const userStore = useUserStore(); // 实例化用户Store

onMounted(() => {
  bookStore.GetAllBooks();
  console.log('图书加载成功', bookStore.bookList);
});

// 封装加入购物车逻辑（可选，也可直接在模板中调用）
const handleAddToCart = (bookID) => {
  // 额外的前置校验（如库存判断，根据实际需求添加）
  if (!bookID) {
    ElMessage.warning('图书信息异常，无法添加');
    return;
  }
  // 调用购物车Store的添加方法
  cartStore.InsertCart(bookID);
};
</script>

<template>
  <div class="books-section">
    <div class="container">
      <HomePanel title="经典推荐">
        <!-- 图书网格 -->
        <el-row :gutter="30" class="books-grid">
          <el-col 
            :xs="12" 
            :sm="8" 
            :md="6" 
            :lg="6"  
            :xl="6" 
            class="book-card-col"
            v-for="book in bookStore.bookList" 
            :key="book.bookID"
          >
            <el-card class="book-card">
              <!-- 图书图片区域 -->
              <div class="book-image">
                <img :src="book.bookImgUrl" :alt="book.bookName + '封面'" class="cover-img">
              </div>
              <!-- 图书信息 -->
              <div class="book-info">
                <h3 class="book-title">{{ book.bookName }}</h3>
                <p class="book-author">{{ book.bookAuthor }}</p>
                <p class="book-author">{{ book.bookType }}</p>
                <div class="book-price">
                  <span class="current-price">￥{{ book.bookPrice.toFixed(2) }}</span>
                </div>
                
                <!-- 加入购物车按钮（修正方法调用） -->
                <button 
                  class="add-to-cart-btn" 
                  @click="handleAddToCart(book.bookID)"
                >
                  <i class="iconfont icon-shopping-cart"></i> 加入购物车
                </button>
              </div>
            </el-card>
          </el-col>
        </el-row>
      </HomePanel>
    </div>
  </div>
</template>

<style scoped lang="scss"> 
/* 图书展示区域整体样式 */
.books-section {
  padding: 40px 0;
}

/* 网格布局容器 */
.books-section .books-grid {
  margin-bottom: 40px;
}

/* 图书卡片列容器（控制卡片间距） */
.books-section .book-card-col {
  margin-bottom: 30px;
}

/* 图书卡片容器 */
.books-section .book-card {
  height: 100%;
  overflow: hidden;
  border: none;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.08);
  transition: all 0.3s ease;
}

/* 卡片悬停效果 */
.books-section .book-card:hover {
  transform: translateY(-5px);
  box-shadow: 0 10px 20px rgba(0, 0, 0, 0.1);
}

/* 图书图片容器（维持3:4比例） */
.books-section .book-image {
  position: relative;
  padding-top: 133%; /* 高度=宽度*1.33，实现3:4比例 */
  overflow: hidden;
}

/* 图书封面图片 */
.books-section .book-image .cover-img {
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  object-fit: cover; /* 保持图片比例，裁剪多余部分 */
  transition: transform 0.5s ease;
}

/* 图片悬停放大效果 */
.books-section .book-card:hover .cover-img {
  transform: scale(1.05);
}

/* 图片操作按钮容器（默认隐藏，悬停显示） */
.books-section .book-image .book-actions {
  position: absolute;
  bottom: 0;
  left: 0;
  right: 0;
  background: rgba(0, 0, 0, 0.6);
  display: flex;
  justify-content: center;
  padding: 10px 0;
  transform: translateY(100%); /* 默认隐藏在底部 */
  transition: transform 0.3s ease;
}

/* 卡片悬停时显示操作按钮 */
.books-section .book-card:hover .book-actions {
  transform: translateY(0);
}

/* 操作按钮样式 */
.books-section .book-actions .action-btn {
  background: none;
  border: none;
  color: #fff;
  font-size: 18px;
  margin: 0 10px;
  cursor: pointer;
  transition: color 0.2s;
}

/* 操作按钮悬停效果 */
.books-section .book-actions .action-btn:hover {
  color: #409EFF;
}

/* 图书信息区域 */
.books-section .book-info {
  padding: 15px 10px 10px;
}

/* 图书标题 */
.books-section .book-title {
  font-size: 16px;
  color: #333;
  margin-bottom: 5px;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
  height: 22px; /* 固定高度，避免布局抖动 */
}

/* 作者/类型信息 */
.books-section .book-author {
  font-size: 14px;
  color: #666;
  margin-bottom: 10px;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
  height: 20px; /* 固定高度，保持布局一致 */
}

/* 价格区域 */
.books-section .book-price {
  display: flex;
  align-items: center;
  margin-bottom: 5px;
  flex-shrink: 0; /* 避免flex布局压缩 */
}

/* 当前价格 */
.books-section .current-price {
  font-size: 18px;
  color: #F56C6C;
  font-weight: 500;
  margin-right: 10px;
}

/* 加入购物车按钮 */
.add-to-cart-btn {
  width: 100%; /* 占满卡片宽度 */
  background-color: #165DFF;
  color: white;
  border: none;
  border-radius: 4px;
  padding: 8px 0;
  font-size: 14px;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 6px;
  cursor: pointer;
  transition: all 0.2s ease;
  margin-top: 5px;
}

/* 按钮悬停效果 */
.add-to-cart-btn:hover {
  background-color: #0E42D2;
  transform: translateY(-2px);
}

/* 按钮点击效果 */
.add-to-cart-btn:active {
  transform: translateY(0);
}

/* 购物车图标大小 */
.add-to-cart-btn .icon-shopping-cart {
  font-size: 16px;
}
</style>