<script setup>
import { onMounted,ref } from 'vue';
import { useCartStore } from '@/stores/cartStore';
import { useUserStore } from '@/stores/userStore';
import { useBookStore } from '@/stores/bookStore';
import { useRouter } from 'vue-router';
import { RouterLink } from 'vue-router';

const cartStore = useCartStore();
const userStore = useUserStore();
const bookStore = useBookStore();
const router = useRouter();

// 存储每个商品的当前数量（用于对比变化）
const itemOldNumbers = ref({}); // 格式：{ bookID: 旧数量, ... }

// 初始化购物车
onMounted(async () => {
  if (userStore.isLogin) {
    await cartStore.UpdateNewCart(userStore.UserInfo.userID);
    await bookStore.GetAllBooks();
    const bookMap = bookStore.bookList.reduce((map, book) => {
      // 将购物车中的图书以map的形式存储
      map[book.bookID] = book;
      return map;
    }, {});

    cartStore.setBookMap(bookMap);
    // 初始化旧数量缓存
    cartStore.cartList.forEach(item => {
      itemOldNumbers.value[item.bookID] = item.bookNumber;
    });
  }
});

// 全选/单选
const handleAllCheck = (checked) => {
  cartStore.allCheck(checked);
};
const handleSingleCheck = (item, checked) => {
  cartStore.singleCheck(item.bookID, checked);
};

// 计算小计
const getSubtotal = (item) => {
  const book = cartStore.bookMap[item.bookID] || {};
  return (Number(book.bookPrice) * (item.bookNumber || 1)).toFixed(2);
};

// 数量变化处理（核心：通过@change实现）
const handleQuantityChange = async (newVal, item) => {
  const bookID = item.bookID;
  const oldVal = itemOldNumbers.value[bookID] || 1; // 取缓存的旧值

  // 边界校验：数量不能小于1
  if (newVal < 1) {
    ElMessage.warning("数量不能小于1");
    // 强制恢复为1（避免显示负数）
    item.bookNumber = 1;
    itemOldNumbers.value[bookID] = 1;
    return;
  }

  // 对比新旧值，判断是增加还是减少
  if (newVal > oldVal) {
    // 增加：调用handleIncrement
    await cartStore.handleIncrement(bookID);
  } else if (newVal < oldVal) {
    // 减少：调用handleDecrement
    await cartStore.handleDecrement(bookID);
  } else {
    // 新旧值相同，不执行操作
    return;
  }

  // 更新旧值缓存（同步为最新值）
  itemOldNumbers.value[bookID] = newVal;
};

// 结算按钮点击事件（跳转到结算页）
const handleCheckout = () => {
  // 调用cartStore中的结算跳转方法
  cartStore.goToCheckout();
};


</script>

<template>
  <div class="xtx-cart-page">
    <div class="container m-top-20">
      <!-- 未登录提示 -->
      <div v-if="!userStore.isLogin" class="not-login">
        <el-empty description="请先登录查看购物车">
          <el-button type="primary" @click="router.push('/login')">去登录</el-button>
        </el-empty>
      </div>

      <!-- 已登录购物车 -->
      <div v-else class="cart">
        <table>
          <thead>
            <tr>
              <th width="120">
                <el-checkbox 
                  :model-value="cartStore.isAll" 
                  @change="handleAllCheck"
                  :disabled="cartStore.isEmpty"
                />
              </th>
              <th width="400">商品信息</th>
              <th width="220">单价</th>
              <th width="180">数量</th>
              <th width="180">小计</th>
              <th width="140">操作</th>
            </tr>
          </thead>

          <tbody>
            <!-- 商品列表 -->
            <tr v-for="item in cartStore.cartList" :key="item.bookID">
              <td>
                <el-checkbox 
                  v-model="item.selected" 
                  @change="(checked) => handleSingleCheck(item, checked)"
                  :disabled="cartStore.isLoading"
                />
              </td>
              <td>
                <div class="goods">
                  <RouterLink :to="`/book/${item.bookID}`">
                    <img 
                      :src="cartStore.bookMap[item.bookID]?.bookImgUrl" 
                      :alt="cartStore.bookMap[item.bookID]?.bookName" 
                    />
                  </RouterLink>
                  <div>
                    <p class="name ellipsis">{{ cartStore.bookMap[item.bookID]?.bookName }}</p>
                    <p class="author ellipsis">作者：{{ cartStore.bookMap[item.bookID]?.bookAuthor }}</p>
                  </div>
                </div>
              </td>
              <td class="tc">
                <p>¥{{ cartStore.bookMap[item.bookID]?.bookPrice.toFixed(2) || '0.00' }}</p>
              </td>
              
              <!-- 数量调整控件（核心：使用@change事件） -->
              <td class="tc">
                <el-input-number 
                  v-model="item.bookNumber" 
                  :min="1"
                  :disabled="cartStore.isLoading" 
                  @change="(newVal) => handleQuantityChange(newVal, item)"  
                />
              </td>
              


              <td class="tc">
                <p class="f16 red">¥{{ getSubtotal(item) }}</p>
              </td>
              
              <td class="tc">
                <el-popconfirm 
                  title="确认删除吗？" 
                  @confirm="cartStore.DeleteGood(item.bookID)"
                  :disabled="cartStore.isLoading"
                >
                  <template #reference>
                    <a href="javascript:;" class="delete-btn">删除</a>
                  </template>
                </el-popconfirm>
              </td>
            </tr>

            <!-- 空购物车 -->
            <tr v-if="cartStore.isEmpty && !cartStore.isLoading">
              <td colspan="6">
                <div class="cart-none">
                  <el-empty description="购物车为空">
                    <el-button type="primary" @click="router.push('/')">去逛逛</el-button>
                  </el-empty>
                </div>
              </td>
            </tr>
          </tbody>
        </table>
      </div>

      <!-- 结算栏 -->
      <div v-if="userStore.isLogin && !cartStore.isEmpty" class="action">
        <div class="batch">
          共 {{ cartStore.totalGoodsCount }} 件商品，已选择 {{ cartStore.selectedCount }} 件
          <span class="red"> 合计：¥{{ cartStore.selectedPrice }}</span>
        </div>
        <div class="total">
          <el-button 
            size="large" 
            type="primary" 
            @click="handleCheckout"
            :disabled="cartStore.selectedCount === 0 || cartStore.isLoading"
          >
            结算
          </el-button>
        </div>
      </div>
    </div>
  </div>
</template>

<style scoped lang="scss">
.xtx-cart-page {
  margin-top: 20px;

  .not-login {
    background: #fff;
    padding: 50px 0;
    text-align: center;
  }

  .cart {
    background: #fff;
    color: #666;

    table {
      border-spacing: 0;
      border-collapse: collapse;
      line-height: 24px;
      width: 100%;

      th, td {
        padding: 10px;
        border-bottom: 1px solid #f5f5f5;

        &:first-child {
          text-align: left;
          padding-left: 30px;
          color: #999;
        }
      }

      th {
        font-size: 16px;
        font-weight: normal;
        line-height: 50px;
      }
    }
  }

  .cart-none {
    text-align: center;
    padding: 120px 0;
    background: #fff;
  }

  .tc {
    text-align: center;

    .delete-btn {
      color: #f56c6c;
      &:hover {
        text-decoration: underline;
      }
    }

    .el-input-number {
      margin: 0 auto;
      width: 120px;
    }
  }

  .red {
    color: #f56c6c;
  }

  .f16 {
    font-size: 16px;
  }

  .goods {
    display: flex;
    align-items: center;

    img {
      width: 100px;
      height: 100px;
      object-fit: cover;
      border: 1px solid #f5f5f5;
    }

    > div {
      width: 280px;
      font-size: 16px;
      padding-left: 10px;
      text-align: left;

      .name {
        color: #333;
        margin-bottom: 8px;
      }

      .author, .type {
        font-size: 14px;
        color: #999;
        margin-bottom: 4px;
      }
    }
  }

  .action {
    display: flex;
    background: #fff;
    margin-top: 20px;
    height: 80px;
    align-items: center;
    font-size: 16px;
    justify-content: space-between;
    padding: 0 30px;

    .batch {
      .red {
        font-weight: bold;
        margin: 0 5px;
      }
    }

    .total {
      .el-button {
        padding: 0 30px;
        height: 50px;
        font-size: 16px;

        &:disabled {
          background: #ccc;
          border-color: #ccc;
          cursor: not-allowed;
        }
      }
    }
  }
}

.xtx-cart-page {
  .is-loading {
    pointer-events: none;
    opacity: 0.7;
  }
  .delete-btn {
    color: #f56c6c;
    &:hover {
      text-decoration: underline;
    }
  }
}
</style>
