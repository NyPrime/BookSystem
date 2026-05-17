<script setup>
import { onMounted, ref, watch } from 'vue';
import { useRoute } from 'vue-router';
import { useCountDown } from '@/composable/useCountDown';
import { useOrderStore } from '@/stores/orderStore'; // 导入orderStore
import { ElMessage } from 'element-plus';

// 倒计时功能
const { formatTime, start, seconds } = useCountDown();
const route = useRoute();
const orderStore = useOrderStore(); // 实例化orderStore

// 状态管理
const payInfo = ref({}); // 订单信息：{ totalPrice }
const loading = ref(true); // 加载状态
const error = ref(''); // 错误信息

// 通过orderStore获取订单信息（替换直接API调用）
const getPayInfo = async () => {
  loading.value = true;
  error.value = '';
  try {
    // 1. 提取URL中的orderID（与路由参数匹配）
    const orderID = route.query.orderID; 
    if (!orderID) {
      throw new Error('订单ID不存在，请检查访问链接');
    }

    // 2. 转换为数字类型（匹配后端Long类型）
    const orderIdNum = Number(orderID);
    if (isNaN(orderIdNum) || orderIdNum <= 0) {
      throw new Error('订单ID格式无效');
    }

    // 3. 调用orderStore封装的方法查询订单详情
    const orderInfo = await orderStore.FetchOrder(orderIdNum);
    if (!orderInfo) {
      throw new Error('未查询到订单信息');
    }
    console.log('订单详情：', orderInfo)

    // 4. 提取所需字段（与后端订单对象字段匹配）
    payInfo.value = {
      totalPrice: orderInfo.totalPrice // 订单总价（后端字段为totalPrice）
    };

    // 5. 初始化倒计时（前端本地设置，默认15分钟=900秒）
    start(900);

  } catch (err) {
    error.value = err.message || '订单信息加载失败，请稍后重试';
    console.error('订单信息获取失败：', err);
  } finally {
    loading.value = false;
  }
};

// 点击支付按钮
const handlePay = async () => {
  // 从URL获取orderID（确保参数正确）
  const orderID = route.query.orderID;
  console.log(`Pay组件触发支付，orderID=${orderID}`); // 调试日志

  if (!orderID) {
    ElMessage.error("页面参数错误，未找到订单ID");
    return;
  }

  // 调用支付方法（等待结果）
  const result = await orderStore.PayOrder(orderID);
  if (!result) {
    console.log("支付流程未完成");
  }
};

// 监听倒计时结束
watch(seconds, (newVal) => {
  if (newVal === 0) {
    ElMessage.warning('支付超时，订单已自动取消');
  }
});

// 页面初始化时加载订单信息
onMounted(() => {
  getPayInfo();
  // 监听支付结果回调（从支付页返回时）
  if (route.query.payResult === 'success') {
    ElMessage.success('支付成功！');
  }
});

</script>

<template>
  <div class="xtx-pay-page">
    <div class="container">
      <!-- 加载态 -->
      <div v-if="loading" class="loading-box">
        <span class="icon iconfont icon-loading"></span>
        <span>正在加载订单信息...</span>
      </div>

      <!-- 错误态 -->
      <div v-if="error" class="error-box">
        <span class="icon iconfont icon-warning"></span>
        <span class="error-text">{{ error }}</span>
        <button class="reload-btn" @click="getPayInfo">重新加载</button>
      </div>

      <!-- 正常态（仅展示金额和倒计时） -->
      <div v-else class="pay-info">
        <span class="icon iconfont icon-queren2"></span>
        <div class="tip">
          <p>订单提交成功！请尽快完成支付。</p>
          <p>支付剩余时间：<span class="countdown">{{ formatTime }}</span></p>
        </div>
        <div class="amount">
          <span>应付总额：</span>
          <!-- 展示订单总价（匹配后端totalPrice字段） -->
          <span class="price">¥{{ payInfo.totalPrice?.toFixed(2) }}</span>
        </div>
      </div>
      <!-- 付款方式 -->
      <div class="pay-type">
        <p class="head">选择以下支付方式付款</p>
        <div class="item">
          <p>支付平台</p>
          <a class="btn wx" href="javascript:;"></a>
          <a class="btn alipay" @click="handlePay()"></a>
        </div>
        <div class="item">
          <p>支付方式</p>
          <a class="btn" href="javascript:;">招商银行</a>
          <a class="btn" href="javascript:;">工商银行</a>
          <a class="btn" href="javascript:;">建设银行</a>
          <a class="btn" href="javascript:;">农业银行</a>
          <a class="btn" href="javascript:;">交通银行</a>
        </div>
      </div>
    </div>
  </div>
</template>

<style scoped lang="scss">
.xtx-pay-page {
  margin-top: 20px;
  background-color: #f5f5f5;
  padding: 50px 0;

  .container {
    width: 1200px;
    margin: 0 auto;
  }

  // 加载态
  .loading-box {
    background: #fff;
    padding: 80px 0;
    text-align: center;
    .icon {
      color: #1dc779;
      font-size: 40px;
      margin-right: 10px;
    }
  }

  // 错误态
  .error-box {
    background: #fff;
    padding: 80px 0;
    text-align: center;
    .icon {
      color: #ff4d4f;
      font-size: 40px;
      margin-right: 10px;
    }
    .error-text {
      font-size: 16px;
      color: #333;
      margin: 0 10px;
    }
    .reload-btn {
      margin-left: 20px;
      padding: 6px 20px;
      background: #fff;
      border: 1px solid #e4e4e4;
      cursor: pointer;
      &:hover {
        border-color: #1dc779;
        color: #1dc779;
      }
    }
  }

  // 正常态
  .pay-info {
    background: #fff;
    display: flex;
    align-items: center;
    padding: 0 80px;
    height: 200px;
    border-radius: 4px;

    .icon {
      font-size: 60px;
      color: #1dc779;
    }

    .tip {
      padding-left: 20px;
      flex: 1;
      p {
        &:first-child {
          font-size: 18px;
          color: #333;
          margin-bottom: 10px;
        }
        &:last-child {
          color: #666;
          .countdown {
            color: #ff4d4f;
            font-weight: 500;
            margin: 0 5px;
          }
        }
      }
    }

    .amount {
      text-align: right;
      min-width: 200px;
      span {
        &:first-child {
          font-size: 14px;
          color: #666;
        }
        &:last-child {
          color: #ff4d4f;
          font-size: 24px;
          font-weight: 700;
          margin-left: 10px;
        }
      }
    }
  }
}

.pay-type {
  margin-top: 20px;
  background-color: #fff;
  padding-bottom: 70px;

  p {
    line-height: 70px;
    height: 70px;
    padding-left: 30px;
    font-size: 16px;

    &.head {
      border-bottom: 1px solid #f5f5f5;
    }
  }

  .btn {
    width: 150px;
    height: 50px;
    border: 1px solid #e4e4e4;
    text-align: center;
    line-height: 48px;
    margin-left: 30px;
    color: #666666;
    display: inline-block;

    &.active,
    &:hover {
      border-color: $xtxColor;
      cursor: pointer;
      
    }

    &.alipay {
      background: url(https://cdn.cnbj1.fds.api.mi-img.com/mi-mall/7b6b02396368c9314528c0bbd85a2e06.png) no-repeat center / contain;
    }

    &.wx {
      background: url(https://cdn.cnbj1.fds.api.mi-img.com/mi-mall/c66f98cff8649bd5ba722c2e8067c6ca.jpg) no-repeat center / contain;
    }
  }
}
</style>