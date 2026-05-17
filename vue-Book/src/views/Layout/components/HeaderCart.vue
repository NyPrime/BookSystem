<script setup>
import { useBookStore } from '@/stores/bookStore';
import { useCartStore } from '@/stores/cartStore';
import { useUserStore } from '@/stores/userStore';
import { ref, onMounted, watch } from 'vue';
import { RouterLink } from 'vue-router';
import { useRouter } from 'vue-router';

const bookStore = useBookStore();
const userStore = useUserStore();
const cartStore = useCartStore();
const currentBooks = ref({}); // 图书详情映射
const router = useRouter();

// 加载图书详情并同步到cartStore
const loadBook = async (bookId) => {
  if (!bookId) return;
  if (currentBooks.value[bookId]) return;
  const book = await bookStore.GetBookById(bookId);
  currentBooks.value[bookId] = book || {
    bookName: '未知图书',
    bookPrice: '0.00',
    bookImgUrl: '默认图片路径'
  };
  // 将图书映射同步到cartStore
  cartStore.setBookMap(currentBooks.value);
};

// 监听购物车变化，加载图书详情并同步映射
watch( () => cartStore.cartList, async (newCartList) => {
  const bookIds = newCartList.map(item => item.bookID).filter(Boolean);
  for (const id of bookIds) await loadBook(id);
},
  { immediate: true }
);

onMounted(async () => {
  if (userStore.UserInfo?.userID) {
    await cartStore.UpdateNewCart(userStore.UserInfo.userID);
    console.log("已加载购物车,购物车长度为：", cartStore.totalGoodsCount);
  } else {
    console.log("用户未登录，无法加载购物车");
  }
});
</script>

<template>
  <div class="cart">
    <!-- 购物车图标旁显示商品总件数 -->
    <a class="curr" href="javascript:;">
      <i class="iconfont icon-cart"></i>
      <em>{{ cartStore.totalGoodsCount }}</em>
    </a>
    <div class="layer">
      <div class="list">
        <!-- 空购物车提示 -->
        <div v-if="cartStore.isEmpty" class="empty">
          购物车为空，快去添加商品吧~
        </div>

        <!-- 购物车商品列表 -->
        <div class="item" v-for="item in cartStore.cartList" :key="item.bookID">
          <RouterLink to="">
            <img 
              :src="currentBooks[item.bookID]?.bookImgUrl" 
              :alt="currentBooks[item.bookID]?.bookName" 
              class="cover-img"
            >
            <div class="center">
              <p class="name ellipsis-2">
                {{ currentBooks[item.bookID]?.bookName || '加载中...' }}
              </p>
              <p class="attr ellipsis">
                {{ currentBooks[item.bookID]?.bookAuthor || '' }}
              </p>
            </div>
            <div class="right">
              <p class="price">&yen;{{ currentBooks[item.bookID]?.bookPrice || '0.00' }}</p>
              <p class="count">x{{ item.bookNumber || 1 }}</p>
            </div>
          </RouterLink>
          <i class="iconfont icon-close-new" @click="cartStore.DeleteGood(item.bookID)"></i>
        </div>
      </div>
      <div class="foot">
        <div class="total">
          <!-- 使用cartStore中的计算属性 -->
          <p>共 {{ cartStore.totalItemCount }} 种商品</p>
          <p>&yen;{{ cartStore.totalPrice }}</p>
        </div>
        <el-button size="large" type="primary" @click="router.push('/cartlist')" >去购物车结算</el-button>
      </div>
    </div>
  </div>
</template>

<style scoped lang="scss">

/* 补充空购物车样式 */
.empty {
  text-align: center;
  padding: 50px 0;
  color: #999;
}

/* 确保图片样式正确 */
.cover-img {
  width: 80px;
  height: 100px;
  object-fit: cover;
}

.cart {
  width: 50px;
  position: relative;
  z-index: 600;

  .curr {
    height: 32px;
    line-height: 32px;
    text-align: center;
    position: relative;
    display: block;

    .icon-cart {
      color: #ffffff; /* 橙色，替换为你需要的颜色 */
      font-size: 22px;
    }

    em {
      font-style: normal;
      position: absolute;
      right: 0;
      top: 0;
      padding: 1px 6px;
      line-height: 1;
      background: $helpColor;
      color: #fff;
      font-size: 12px;
      border-radius: 10px;
      font-family: Arial;
    }
  }

  &:hover {
    .layer {
      opacity: 1;
      transform: none;
    }
  }

  .layer {
    opacity: 0;
    transition: all 0.4s 0.2s;
    transform: translateY(-200px) scale(1, 0);
    width: 400px;
    height: 400px;
    position: absolute;
    top: 50px;
    right: 0;
    box-shadow: 0 0 10px rgba(0, 0, 0, 0.2);
    background: #fff;
    border-radius: 4px;
    padding-top: 10px;

    &::before {
      content: "";
      position: absolute;
      right: 14px;
      top: -10px;
      width: 20px;
      height: 20px;
      background: #fff;
      transform: scale(0.6, 1) rotate(45deg);
      box-shadow: -3px -3px 5px rgba(0, 0, 0, 0.1);
    }

    .foot {
      position: absolute;
      left: 0;
      bottom: 0;
      height: 70px;
      width: 100%;
      padding: 10px;
      display: flex;
      justify-content: space-between;
      background: #f8f8f8;
      align-items: center;

      .total {
        padding-left: 10px;
        color: #999;

        p {
          &:last-child {
            font-size: 18px;
            color: $priceColor;
          }
        }
      }
    }
  }

  .list {
    height: 310px;
    overflow: auto;
    padding: 0 10px;

    &::-webkit-scrollbar {
      width: 10px;
      height: 10px;
    }

    &::-webkit-scrollbar-track {
      background: #f8f8f8;
      border-radius: 2px;
    }

    &::-webkit-scrollbar-thumb {
      background: #eee;
      border-radius: 10px;
    }

    &::-webkit-scrollbar-thumb:hover {
      background: #ccc;
    }

    .item {
      border-bottom: 1px solid #f5f5f5;
      padding: 10px 0;
      position: relative;

      i {
        position: absolute;
        bottom: 38px;
        right: 0;
        opacity: 0;
        color: #666;
        transition: all 0.5s;
      }

      &:hover {
        i {
          opacity: 1;
          cursor: pointer;
        }
      }

      a {
        display: flex;
        align-items: center;

        img {
          height: 80px;
          width: 80px;
        }

        .center {
          padding: 0 10px;
          width: 200px;

          .name {
            font-size: 16px;
          }

          .attr {
            color: #999;
            padding-top: 5px;
          }
        }

        .right {
          width: 100px;
          padding-right: 20px;
          text-align: center;

          .price {
            font-size: 16px;
            color: $priceColor;
          }

          .count {
            color: #999;
            margin-top: 5px;
            font-size: 16px;
          }
        }
      }
    }
  }
}
</style>