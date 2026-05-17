<script setup>
import { onMounted, ref } from 'vue';
import { useRouter, useRoute } from 'vue-router';
import { useOrderStore } from '@/stores/orderStore';
import { ElMessage, ElLoading, ElButton } from 'element-plus';
import dayjs from 'dayjs';

const router = useRouter();
const route = useRoute();
const orderStore = useOrderStore();

// 状态管理
const loading = ref(true); // 加载中
const orderDetail = ref({}); // 订单详情
const paySuccess = ref(false); // 支付成功标识

// 重新查询订单结果（解决“回调延迟”问题）
const reFetchOrder = async () => {
  const orderID = route.query.out_trade_no;
  if (!orderID) {
    ElMessage.error("订单号不存在，无法重新查询");
    return;
  }

  loading.value = true;
  try {
    // 优先查详情，无结果则查基础订单
    orderDetail.value = await orderStore.FetchOrderDetail(orderID) || await orderStore.FetchOrder(orderID);
    
    if (orderDetail.value) {
      // 兼容后端返回：orderStatus 可能是枚举对象（含 desc）或直接字符串
      const statusDesc = orderDetail.value.orderStatus?.desc || orderDetail.value.orderStatus;
      paySuccess.value = ["已支付", "待发货"].includes(statusDesc); // 与后端状态匹配
    } else {
      ElMessage.error("未查询到该订单信息");
    }
  } catch (error) {
    ElMessage.error("重新查询失败，请稍后再试");
  } finally {
    loading.value = false;
  }
};

// 跳转至订单详情页
const goToOrderDetail = () => {
  if (orderDetail.value?.orderID) {
    router.push(`/orderDetail?orderID=${orderDetail.value.orderID}`);
  } else {
    ElMessage.warning("无法获取订单ID，无法查看详情");
  }
};

// 初始化查询支付结果
onMounted(async () => {
  // 1. 从URL提取订单号（支付宝返回的 out_trade_no = 你的 orderID）
  const orderID = route.query.out_trade_no;
  console.log("从支付回调获取的订单号：", orderID); // 调试日志

  if (!orderID) {
    ElMessage.error("订单号不存在，无法查询支付结果");
    loading.value = false;
    return;
  }

  // 2. 显示加载中（提升用户体验）
  const loadingInstance = ElLoading.service({
    lock: true,
    text: '正在查询支付结果...',
    background: 'rgba(255, 255, 255, 0.7)'
  });

  try {
    // 3. 调用 Store 获取订单详情
    orderDetail.value = await orderStore.FetchOrder(orderID);

    // 4. 校验订单数据是否存在
    if (!orderDetail.value) {
      ElMessage.error("未查询到该订单信息");
      loading.value = false;
      loadingInstance.close();
      return;
    }

    // 5. 判断支付状态（关键：与后端返回的 statusDesc 匹配）
    const statusDesc = orderDetail.value;
    paySuccess.value = statusDesc;
    console.log("订单状态描述：", statusDesc, "，支付成功：", paySuccess.value); // 调试日志

  } catch (error) {
    console.error("查询支付结果异常：", error);
    ElMessage.error("网络异常，支付结果查询失败");
  } finally {
    // 6. 关闭加载，渲染页面
    loading.value = false;
    loadingInstance.close();
  }
});


</script>

<template>
  <div class="xtx-pay-page">
    <div class="container">
      <!-- 加载中提示 -->
      <el-loading 
        v-if="loading" 
        lock 
        text="正在查询支付结果..." 
        background="rgba(255, 255, 255, 0.7)"
      ></el-loading>

      <!-- 支付结果区域 -->
      <div class="pay-result" v-else>
        <!-- 成功/失败图标 -->
        <span class="iconfont icon-queren2 green" v-if="paySuccess"></span>
        <span class="iconfont icon-shanchu red" v-else></span>

        <!-- 结果标题 -->
        <p class="tit">支付{{ paySuccess ? '成功' : '失败' }}</p>

        <!-- 提示文本（区分成功/失败） -->
        <p class="tip" v-if="paySuccess">
          我们将尽快为您发货，收货期间请保持手机畅通
        </p>
        <p class="tip red" v-else>
          支付未完成，请重新查询或尝试支付
        </p>

        <!-- 重新查询按钮（失败/延迟时可用） -->
        <el-button 
          type="default" 
          size="small" 
          @click="reFetchOrder" 
          style="margin: 15px 0;"
          v-if="!paySuccess"
        >
          重新查询支付结果
        </el-button>

        <!-- 订单信息（确保数据存在再显示，避免空值） -->
        <div class="order-info" v-if="orderDetail">
          <p>订单号：<span>{{ orderDetail.orderID || '未知' }}</span></p>
          <p>支付宝交易号：<span>{{ orderDetail.alipayTradeNo || '未知' }}</span></p>
          <p>支付时间：
            <span>
              {{ orderDetail.payTime 
                ? dayjs(orderDetail.payTime).format('YYYY-MM-DD HH:mm:ss') 
                : '暂无（支付可能延迟，请点击“重新查询”）' 
              }}
            </span>
          </p>
          <p>支付方式：<span>支付宝</span></p>
          <p>支付金额：
            <span class="price">
              ¥{{ (orderDetail.totalPrice || 0).toString() || '0.00' }}
            </span>
          </p>
        </div>

        <!-- 操作按钮 -->
        <div class="btn">
          <el-button type="primary" style="margin-right:20px" @click="goToOrderDetail">
            查看订单
          </el-button>
          <el-button @click="router.push('/')">进入首页</el-button>
          <!-- 重新支付按钮（仅失败且有订单ID时显示） -->
          <el-button 
            type="danger" 
            style="margin-left:20px" 
            @click="orderStore.PayOrder(orderDetail?.orderID)" 
            v-if="!paySuccess && orderDetail?.orderID"  
          >
            重新支付
          </el-button>
        </div>

        <!-- 温馨提示 -->
        <p class="alert">
          <span class="iconfont icon-tip"></span>
          温馨提示：一鸣书店不会以订单异常、系统升级为由要求您点击任何网址链接进行退款操作，保护资产、谨慎操作。
        </p>
      </div>
    </div>
  </div>
</template>

<style scoped lang="scss">
// 基础样式（不变，新增重新查询按钮样式）
.xtx-pay-page {
  background-color: #f5f5f5;
  padding: 30px 0;
}

.container {
  width: 1200px;
  margin: 0 auto;
}

.pay-result {
  padding: 80px 0;
  background: #fff;
  text-align: center;
  border-radius: 8px;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.05);

  > .iconfont {
    font-size: 80px;
    margin-bottom: 20px;
  }

  .green {
    color: #1dc779;
  }

  .red {
    color: #ff4d4f;
  }

  .tit {
    font-size: 22px;
    font-weight: 500;
    margin-bottom: 10px;
  }

  .tip {
    color: #666;
    font-size: 16px;
  }

  .order-info {
    text-align: left;
    width: 600px;
    margin: 20px auto 40px;
    border-top: 1px solid #f0f0f0;
    border-bottom: 1px solid #f0f0f0;
    padding: 20px 0;

    p {
      line-height: 36px;
      font-size: 15px;
      color: #333;

      span {
        color: #666;
        margin-left: 10px;
      }

      .price {
        color: #ff4d4f;
        font-weight: 500;
      }
    }
  }

  .btn {
    margin-bottom: 50px;
  }

  .alert {
    font-size: 12px;
    color: #999;
    padding: 0 20px;
    line-height: 1.5;
  }
}
</style>