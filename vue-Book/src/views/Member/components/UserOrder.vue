<script setup>
import { ref, onMounted, computed } from 'vue';
import { useOrderStore } from '@/stores/orderStore';
import { useBookStore } from '@/stores/bookStore';
import { useRouter } from 'vue-router';

// 引入订单Store和图书Store
const orderStore = useOrderStore();
const bookStore = useBookStore();
const router = useRouter();

// tab列表 - 与订单状态对应
const tabTypes = [
  { name: "ALL", label: "全部订单", status: null },
  { name: "UNPAID", label: "未支付", status: "未支付" },
  { name: "PAID", label: "待发货", status: "待发货" },
  { name: "SHIPPED", label: "已发货", status: "已发货" },
  { name: "COMPLETED", label: "已签收", status: "已签收" },
  { name: "CANCELLED", label: "已取消", status: "已取消" },
];

// 订单列表和分页参数
const orderList = ref([]);
const filteredOrders = ref([]);
// 存储每个订单的详情，key为orderID
const orderDetailsMap = ref({});
const total = ref(0);
const params = ref({
  currentTab: "ALL",
  page: 1,
  pageSize: 5
});

// 获取订单列表并加载详情
const getOrderList = async () => {
  try {
    // 从orderStore获取用户订单
    const orders = await orderStore.FetchOrdersByUser();
    console.log("订单组件列表:", orders);
    orderList.value = orders || [];
    filterOrders();
    
    // 确保图书数据已加载
    await bookStore.GetAllBooks();
    
    // 加载所有订单的详情
    await loadAllOrderDetails();
  } catch (error) {
    console.error("获取订单列表失败:", error);
    ElMessage.error("获取订单列表失败");
  }
};

// 加载所有订单的详情
const loadAllOrderDetails = async () => {
  try {
    // 清空之前的详情数据
    orderDetailsMap.value = {};
    
    // 遍历订单列表，获取每个订单的详情
    for (const order of orderList.value) {
      // 如果已经获取过详情，跳过
      if (orderDetailsMap.value[order.orderID]) continue;
      
      // 获取订单详情
      const detail = await orderStore.FetchOrderDetail(order.orderID);
      if (detail) {
        orderDetailsMap.value[order.orderID] = detail;
      }
    }
    
    console.log("所有订单详情加载完成", orderDetailsMap.value);
  } catch (error) {
    console.error("加载订单详情失败:", error);
    ElMessage.error("加载订单详情失败");
  }
};

// 根据当前tab筛选订单
const filterOrders = () => {
  const currentTab = tabTypes.find(tab => tab.name === params.value.currentTab);
  
  if (currentTab.status === null) {
    // 全部订单
    filteredOrders.value = orderList.value;
  } else {
    // 按状态筛选
    filteredOrders.value = orderList.value.filter(
      order => order.orderStatus === currentTab.status
    );
  }
  
  // 更新总数
  total.value = filteredOrders.value.length;
};

// tab切换
const tabChange = (tabName) => {
  params.value.currentTab = tabName;
  params.value.page = 1; // 重置到第一页
  filterOrders();
};

// 页数切换
const pageChange = (page) => {
  params.value.page = page;
};

// 计算当前页显示的订单
const currentPageOrders = computed(() => {
  const startIndex = (params.value.page - 1) * params.value.pageSize;
  const endIndex = startIndex + params.value.pageSize;
  return filteredOrders.value.slice(startIndex, endIndex);
});

// 格式化订单状态显示
const formatOrderStatus = (status) => {
  const statusMap = {
    "未支付": "未支付",
    "待发货": "待发货",
    "已发货": "已发货",
    "已签收": "已签收",
    "已取消": "已取消"
  };
  return statusMap[status] || status;
};

// 支付订单
const handlePay = async (orderID) => {
  console.log(`UserOrder组件触发支付，orderID=${orderID}`); // 调试日志

  if (!orderID) {
    ElMessage.error("订单ID无效");
    return;
  }

  // 调用支付方法
  const result = await orderStore.PayOrder(orderID);
  if (!result) {
    console.log("支付流程未完成");
  }
  // 支付后重新加载订单列表和详情
  getOrderList();
};

// 取消订单
const handleCancel = async (orderID) => {
  await orderStore.CancelOrder(orderID);
  // 取消后重新加载订单列表和详情
  getOrderList();
};

// ... 原有代码保持不变 ...

// 处理订单删除
const handleDelete = async (orderID) => {
  // 1. 二次确认（避免误删，必须用户确认后才执行）
  try {
    await ElMessageBox.confirm(
      "确定要删除该订单吗？删除后数据不可恢复！",
      "删除订单确认",
      {
        confirmButtonText: "确认删除",
        cancelButtonText: "取消",
        type: "warning", // 警告类型弹窗（红色图标）
        confirmButtonClass: "el-button--danger", // 确认按钮为危险色
        closeOnClickModal: false, // 点击弹窗外部不关闭
        closeOnPressEscape: false // 按ESC不关闭
      }
    );

    // 2. 调用orderStore的删除方法
    const deleteSuccess = await orderStore.DeleteOrder(orderID);
    
    // 3. 删除成功后重新加载订单列表和详情（保持数据同步）
    if (deleteSuccess) {
      await getOrderList();
    }

  } catch (error) {
    // 4. 用户点击“取消”时，不执行任何操作（捕获confirm的reject）
    if (error !== "cancel") {
      ElMessage.error("删除操作异常，请重试");
      console.error("删除订单确认弹窗异常：", error);
    }
  }
};

// 确认收货
const handleConfirmReceipt = async (orderID) => {
  await orderStore.ConfirmReceipt(orderID);
  // 确认后重新加载订单列表和详情
  getOrderList();
};

// 查看订单详情
const viewOrderDetail = (orderID) => {
  router.push(`/order-detail?orderId=${orderID}`);
};

// 页面加载时获取订单列表和图书数据
onMounted(async () => {
  // 先加载图书数据，以便后续可以同步获取图书信息
  await bookStore.GetAllBooks();
  getOrderList();
});
</script>

<template>
  <div class="order-container">
    <el-tabs 
      v-model="params.currentTab" 
      @tab-change="tabChange"
      type="card"
    >
      <!-- tab切换 -->
      <el-tab-pane 
        v-for="item in tabTypes" 
        :key="item.name" 
        :label="item.label" 
        :name="item.name" 
      />

      <div class="main-container">
        <div class="holder-container" v-if="currentPageOrders.length === 0">
          <el-empty description="暂无订单数据" />
        </div>
        <div v-else>
          <!-- 订单列表 -->
          <div class="order-item" v-for="order in currentPageOrders" :key="order.orderID">
            <div class="head">
              <span>下单时间：{{ order.orderTime }}</span>
              <span>订单编号：{{ order.orderID }}</span>
              <!-- 未付款显示倒计时 -->
              <span class="down-time" v-if="order.orderStatus === '未支付'">
                <i class="el-icon-clock" style="margin-right: 5px;"></i>
                <b>付款截止: 30分钟内</b>
              </span>
            </div>
            <div class="body">
              <div class="column goods">
                <ul>
                  <!-- 显示订单详情中的商品 -->
                  <li v-for="(item, index) in orderDetailsMap[order.orderID]" :key="index">
                    <!-- 获取图书信息 -->
                    <template v-if="bookStore.getBookByIdSync(item.bookID)">
                      <a class="image" href="javascript:;" @click="viewOrderDetail(order.orderID)">
                        <img 
                          :src="bookStore.getBookByIdSync(item.bookID).bookImgUrl || `https://picsum.photos/seed/${item.bookID}/70/70`" 
                          :alt="bookStore.getBookByIdSync(item.bookID).bookName || `商品${item.bookID}`" 
                        />
                      </a>
                      <div class="info">
                        <p class="name ellipsis-2">
                          {{ bookStore.getBookByIdSync(item.bookID).bookName || `商品${item.bookID}` }}
                        </p>
                        <p class="attr ellipsis">
                          <span>作者: {{ bookStore.getBookByIdSync(item.bookID).bookAuthor || '未知' }}</span>
                        </p>
                        <p class="attr ellipsis">
                          <span>数量: {{ item.bookNumber }}</span>
                        </p>
                      </div>
                      <div class="price">¥{{ item.bookPrice.toFixed(2) }}</div>
                      <div class="count">x{{ item.bookNumber }}</div>
                    </template>
                  </li>
                </ul>
              </div>
              <div class="column state">
                <p>{{ formatOrderStatus(order.orderStatus) }}</p>
                <p v-if="order.orderStatus === '已发货'">
                  <a href="javascript:;" class="green" @click="viewOrderDetail(order.orderID)">查看物流</a>
                </p>
                <p v-if="order.orderStatus === '已签收'">
                  <a href="javascript:;" class="green">评价商品</a>
                </p>
              </div>
              <div class="column amount">
                <p class="red">¥{{ order.totalPrice.toFixed(2) }}</p>
                <p>（含运费：¥0.00）</p>
                <p>在线支付</p>
              </div>
              <div class="column action">
                <!-- 未支付状态显示支付和取消按钮 -->
                <el-button 
                  v-if="order.orderStatus === '未支付'" 
                  type="primary"
                  size="small"
                  @click="handlePay(order.orderID)"
                >
                  立即付款
                </el-button>
                <el-button 
                  v-if="order.orderStatus === '未支付'" 
                  type="default"
                  size="small"
                  @click="handleCancel(order.orderID)"
                >
                  取消订单
                </el-button>
                
                <!-- 已发货状态显示确认收货按钮 -->
                <el-button 
                  v-if="order.orderStatus === '已发货'" 
                  type="primary" 
                  size="small"
                  @click="handleConfirmReceipt(order.orderID)"
                >
                  确认收货
                </el-button>

                 <!-- 删除按钮（仅“已取消”“已签收”状态显示） -->
                  <el-button 
                    v-if="['已取消', '已签收'].includes(order.orderStatus)" 
                    type="danger"  
                    size="small"
                    @click="handleDelete(order.orderID)"
                    style="margin-bottom: 10px; width: 100px;"  
                  >
                    删除订单
                  </el-button>
                
                <p><a href="javascript:;" @click="viewOrderDetail(order.orderID)">查看详情</a></p>
                <p v-if="['待发货', '已发货', '已签收', '已取消'].includes(order.orderStatus)">
                  <a href="javascript:;" @click="router.push('/')">再次购买</a>
                </p>
                <p v-if="['已签收', '已取消'].includes(order.orderStatus)">
                  <a href="javascript:;">申请售后</a>
                </p>
              </div>
            </div>
          </div>
          <!-- 分页 -->
          <div class="pagination-container">
            <el-pagination 
              :total="total" 
              @current-change="pageChange" 
              :page-size="params.pageSize" 
              :current-page="params.page"
              background 
              layout="prev, pager, next" 
            />
          </div>
        </div>
      </div>
    </el-tabs>
  </div>
</template>

<style scoped lang="scss">
/* 样式保持不变 */
.order-container {
  padding: 10px 20px;

  .pagination-container {
    display: flex;
    justify-content: center;
    margin-top: 20px;
  }

  .main-container {
    min-height: 500px;
    margin-top: 20px;

    .holder-container {
      min-height: 500px;
      display: flex;
      justify-content: center;
      align-items: center;
    }
  }
}

.order-item {
  margin-bottom: 20px;
  border: 1px solid #f5f5f5;
  border-radius: 4px;

  .head {
    height: 50px;
    line-height: 50px;
    background: #f5f5f5;
    padding: 0 20px;
    overflow: hidden;

    span {
      margin-right: 20px;
      color: #666;

      &.down-time {
        margin-right: 0;
        float: right;
        color: #ff4d4f;

        i {
          vertical-align: middle;
        }

        b {
          vertical-align: middle;
          font-weight: normal;
        }
      }
    }
  }

  .body {
    display: flex;
    align-items: stretch;

    .column {
      border-left: 1px solid #f5f5f5;
      text-align: center;
      padding: 20px;
      color: #333;

      >p {
        padding-top: 10px;
        margin: 0;
      }

      &:first-child {
        border-left: none;
      }

      &.goods {
        flex: 1;
        padding: 0;
        align-self: center;

        ul {
          list-style: none;
          margin: 0;
          padding: 0;

          li {
            border-bottom: 1px solid #f5f5f5;
            padding: 10px;
            display: flex;
            align-items: center;

            &:last-child {
              border-bottom: none;
            }

            .image {
              width: 70px;
              height: 70px;
              border: 1px solid #f5f5f5;
              display: inline-block;

              img {
                width: 100%;
                height: 100%;
                object-fit: cover;
              }
            }

            .info {
              width: 220px;
              text-align: left;
              padding: 0 10px;

              p {
                margin: 0 0 5px 0;

                &.name {
                  height: 38px;
                  line-height: 19px;
                  overflow: hidden;
                }

                &.attr {
                  color: #999;
                  font-size: 12px;

                  span {
                    margin-right: 5px;
                  }
                }
              }
            }

            .price {
              width: 100px;
              color: #ff4d4f;
            }

            .count {
              width: 80px;
              color: #666;
            }
          }
        }
      }

      &.state {
        width: 120px;

        .green {
          color: #52c41a;
          text-decoration: none;

          &:hover {
            text-decoration: underline;
          }
        }
      }

      &.amount {
        width: 200px;

        .red {
          color: #ff4d4f;
          font-weight: bold;
          font-size: 16px;
        }
      }

      &.action {
        width: 140px;

        a {
          display: block;
          color: #1890ff;
          text-decoration: none;
          margin-bottom: 10px;

          &:hover {
            text-decoration: underline;
          }
        }

        .el-button {
          margin-bottom: 10px;
          width: 100px;
        }
      }
    }
  }
}
</style>