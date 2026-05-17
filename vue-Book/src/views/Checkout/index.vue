<script setup>
import { useRouter } from 'vue-router';
import { onMounted, ref, computed } from 'vue';
import { useBookStore } from '@/stores/bookStore';
import { useUserStore } from '@/stores/userStore';
import { useCartStore } from '@/stores/cartStore';
import { useOrderStore } from '@/stores/orderStore';
import { ElMessage } from 'element-plus';

// 状态管理
const bookStore = useBookStore();
const userStore = useUserStore();
const cartStore = useCartStore();
const orderStore = useOrderStore();
const router = useRouter();

// 表单数据
const addressForm = ref({
  receiver: userStore.UserInfo.userName,       // 收货人
  contact: '13413036877',        // 联系方式
  province: '广东省',       // 省份
  city: '惠州市',           // 城市
  district: '惠城区',       // 区/县
  address: '1145141919810号路'         // 详细地址
});

// 选择状态
const deliveryTime = ref('unlimited');  // 配送时间
const paymentMethod = ref('online');     // 支付方式
const isSubmitting = ref(false);        // 提交状态

// 购物车选中商品
const selectedGoods = computed(() => {
  return cartStore.selectedGoods;
});

// 订单金额计算
const orderSummary = computed(() => {
  // 商品总价（使用bookStore的同步方法获取价格）
  const totalPrice = selectedGoods.value.reduce((sum, item) => {
    const price = bookStore.getBookByIdSync(item.bookID).bookPrice;
    return sum + (item.bookNumber * Number(price));
  }, 0);
  
  // 运费计算（满99元免运费）
  const postFee = totalPrice >= 99 ? 0 : 10;
  
  // 应付总额
  const totalPayPrice = totalPrice + postFee + (paymentMethod.value === 'offline' ? 5 : 0);
  
  return {
    goodsCount: selectedGoods.value.reduce((count, item) => count + item.bookNumber, 0),
    totalPrice,
    postFee,
    totalPayPrice
  };
});

// 初始化：检查登录和购物车
onMounted(async () => {
  if (!userStore.isLogin) {
    ElMessage.warning('请先登录');
    router.push('/login');
    return;
  }
  
  // 确保图书数据已加载
  await bookStore.GetAllBooks();
  
  // 检查是否有选中商品
  if (selectedGoods.value.length === 0) {
    ElMessage.warning('请选择要购买的商品');
    router.push('/cartlist');
  }

  console.log("手机号码为：",addressForm.value.contact)
  
});

// 表单验证
const validateForm = () => {
  const { receiver, contact, province, city, district, address } = addressForm.value;
  
  if (!receiver.trim()) {
    ElMessage.warning('请填写收货人');
    return false;
  }
  
  if (!contact.trim() || !/^1[3-9]\d{9}$/.test(contact)) {
    ElMessage.warning('请填写正确的手机号');
    return false;
  }
  
  if (!province || !city || !district) {
    ElMessage.warning('请选择完整地址');
    return false;
  }
  
  if (!address.trim()) {
    ElMessage.warning('请填写详细地址');
    return false;
  }
  
  if (selectedGoods.value.length === 0) {
    ElMessage.warning('请选择要购买的商品');
    return false;
  }
  
  return true;
};

// 提交订单
const createOrder = async () => {
  if (isSubmitting.value) return;
  if (!validateForm()) return;
  try {
    isSubmitting.value = true;
    
    // 步骤1：先初始化订单商品信息（从购物车）
    const initSuccess = orderStore.InitOrderFromCart();
    if (!initSuccess) {
      isSubmitting.value = false;
      return;
    }
    
    // 步骤2：再设置地址和其他信息（此时不会被覆盖）
    const fullAddress = `${addressForm.value.province}${addressForm.value.city}${addressForm.value.district}${addressForm.value.address}`;
    orderStore.orderInfo.userID = userStore.UserInfo.userID;
    orderStore.orderInfo.orderAddress = fullAddress; // 这一步在初始化之后，不会被覆盖
    orderStore.orderInfo.totalPrice = orderSummary.value.totalPayPrice;
    orderStore.orderInfo.orderStatus = '未支付';
    orderStore.orderInfo.userPhone = addressForm.value.contact;
    orderStore.orderInfo.orderTime = new Date().toISOString().slice(0, 19);
    console.log("orderInfo此时为：",orderStore.orderInfo);
    
    // 步骤3：执行下单
    await orderStore.CreateOrder();
    
  } catch (error) {
    console.error('下单失败:', error);
    ElMessage.error('下单失败，请重试');
  } finally {
    isSubmitting.value = false;
  }
};

// 地址选择处理
const handleAddressChange = (value, type) => {
  addressForm.value[type] = value;
};

// 书名
const getBookName = (bookID) => {
  return bookStore.getBookByIdSync(bookID).bookName;
};

// 作者
const getBookAuthor = (bookID) => {
  return bookStore.getBookByIdSync(bookID).bookAuthor;
};

// 封面
const getBookCover = (bookID) => {
  return bookStore.getBookByIdSync(bookID).bookImgUrl || '@/assets/images/none.png';
};

// 价格
const getBookPrice = (bookID) => {
  return Number(bookStore.getBookByIdSync(bookID).bookPrice) || 0;
};
</script>

<template>
  <div class="xtx-pay-checkout-page">
    <div class="container">
      <div class="wrapper">
        <!-- 收货地址 -->
        <h3 class="box-title">收货地址</h3>
        <div class="box-body">
          <div class="address-form">
            <el-form layout="inline" :model="addressForm" size="large">
              <el-form-item label="收货人">
                <el-input 
                  v-model="addressForm.receiver" 
                  placeholder="请输入收货人姓名" 
                  style="width: 200px"
                ></el-input>
              </el-form-item>
              
              <el-form-item label="联系方式">
                <el-input 
                  v-model="addressForm.contact" 
                  placeholder="请输入手机号" 
                  style="width: 200px"
                ></el-input>
              </el-form-item>
              
              <el-form-item label="所在地区">
                <el-select 
                  v-model="addressForm.province" 
                  placeholder="省" 
                  style="width: 120px"
                  @change="handleAddressChange($event, 'province')"
                >
                  <el-option label="北京市" value="北京市"></el-option>
                  <el-option label="上海市" value="上海市"></el-option>
                  <el-option label="广东省" value="广东省"></el-option>
                  <!-- 其他省份 -->
                </el-select>
                
                <el-select 
                  v-model="addressForm.city" 
                  placeholder="市" 
                  style="width: 120px; margin: 0 10px"
                  @change="handleAddressChange($event, 'city')"
                >
                  <el-option label="北京市" value="北京市"></el-option>
                  <el-option label="上海市" value="上海市"></el-option>
                  <el-option label="广州市" value="广州市"></el-option>
                  <el-option label="茂名市" value="茂名市"></el-option>
                  <el-option label="惠州市" value="惠州市"></el-option>
                  <!-- 其他城市 -->
                </el-select>
                
                <el-select 
                  v-model="addressForm.district" 
                  placeholder="区/县" 
                  style="width: 120px"
                  @change="handleAddressChange($event, 'district')"
                >
                  <el-option label="朝阳区" value="朝阳区"></el-option>
                  <el-option label="静安区" value="静安区"></el-option>
                  <el-option label="天河区" value="天河区"></el-option>
                  <el-option label="茂南区" value="茂南区"></el-option>
                  <el-option label="惠城区" value="惠城区"></el-option>
                  
                  <!-- 其他区县 -->
                </el-select>
              </el-form-item>
              
              <el-form-item label="详细地址">
                <el-input 
                  v-model="addressForm.address" 
                  placeholder="街道、门牌号等" 
                  style="width: 550px"
                ></el-input>
              </el-form-item>
            </el-form>
          </div>
        </div>
        
        <!-- 商品信息 -->
        <h3 class="box-title">商品信息</h3>
        <div class="box-body">
          <table class="goods">
            <thead>
              <tr>
                <th width="520">商品信息</th>
                <th width="170">单价</th>
                <th width="170">数量</th>
                <th width="170">小计</th>
              </tr>
            </thead>
            <tbody>
              <tr v-for="item in selectedGoods" :key="item.bookID">
                <td>
                  <a href="javascript:;" class="info">
                    <img 
                      :src="getBookCover(item.bookID)" 
                      :alt="getBookName(item.bookID)" 
                      class="book-cover"
                    >
                    <div class="right">
                      <p>{{ getBookName(item.bookID) }}</p>
                      <p class="book-author">作者：{{ getBookAuthor(item.bookID) }}</p>
                    </div>
                  </a>
                </td>
                <td>¥{{ getBookPrice(item.bookID).toFixed(2) }}</td>
                <td>{{ item.bookNumber }}</td>
                <td>¥{{ (getBookPrice(item.bookID) * item.bookNumber).toFixed(2) }}</td>
              </tr>
            </tbody>
          </table>
        </div>
        
        <!-- 配送时间、支付方式、金额明细等保持不变 -->
        <h3 class="box-title">配送时间</h3>
        <div class="box-body">
          <div class="delivery-options">
            <el-radio-group v-model="deliveryTime">
              <el-radio label="unlimited" class="delivery-option">
                <span>不限送货时间：周一至周日</span>
              </el-radio>
              <el-radio label="workday" class="delivery-option">
                <span>工作日送货：周一至周五</span>
              </el-radio>
              <el-radio label="holiday" class="delivery-option">
                <span>双休日、假日送货：周六至周日</span>
              </el-radio>
            </el-radio-group>
          </div>
        </div>
        
        <h3 class="box-title">支付方式</h3>
        <div class="box-body">
          <div class="payment-options">
            <el-radio-group v-model="paymentMethod">
              <el-radio label="online" class="payment-option">
                <span>在线支付</span>
              </el-radio>
              <el-radio label="offline" class="payment-option">
                <span>货到付款</span>
                <span class="payment-note">（需付5元手续费）</span>
              </el-radio>
            </el-radio-group>
          </div>
        </div>
        
        <h3 class="box-title">金额明细</h3>
        <div class="box-body">
          <div class="total">
            <dl>
              <dt>商品件数：</dt>
              <dd>{{ orderSummary.goodsCount }}件</dd>
            </dl>
            <dl>
              <dt>商品总价：</dt>
              <dd>¥{{ orderSummary.totalPrice.toFixed(2) }}</dd>
            </dl>
            <dl>
              <dt>运费：</dt>
              <dd>¥{{ orderSummary.postFee.toFixed(2) }} 
                <span class="free-note" v-if="orderSummary.postFee === 0">（满99元免运费）</span>
              </dd>
            </dl>
            <dl v-if="paymentMethod === 'offline'">
              <dt>手续费：</dt>
              <dd>¥5.00</dd>
            </dl>
            <dl class="total-pay">
              <dt>应付总额：</dt>
              <dd class="price">¥{{ orderSummary.totalPayPrice.toFixed(2) }}</dd>
            </dl>
          </div>
        </div>
        
        <div class="submit">
          <el-button 
            type="primary" 
            size="large" 
            @click="createOrder"
            :loading="isSubmitting"
          >
            提交订单
          </el-button>
        </div>
      </div>
    </div>
  </div>
</template>

<style scoped lang="scss">

.xtx-pay-checkout-page {
  margin-top: 20px;
  background-color: #f5f5f5;
  padding-bottom: 60px;

  .container {
    width: 1200px;
    margin: 0 auto;
  }

  .wrapper {
    background: #fff;
    padding: 0 20px;
    margin-top: 20px;

    .box-title {
      font-size: 16px;
      font-weight: 500;
      padding-left: 10px;
      line-height: 70px;
      border-bottom: 1px solid #f5f5f5;
      color: #333;
    }

    .box-body {
      padding: 20px 0;
    }
  }
}

.address-form {
  padding: 10px;
  background-color: #f9f9f9;
  border-radius: 4px;

  .el-form-item {
    margin-bottom: 15px;
  }

  .el-form-item__label {
    color: #666;
    width: 80px;
  }
}

.goods {
  width: 100%;
  border-collapse: collapse;

  thead {
    background-color: #f5f5f5;
  }

  th, td {
    padding: 15px;
    text-align: center;
    border-bottom: 1px solid #eee;
  }

  .info {
    display: flex;
    align-items: center;
    text-align: left;
    color: #333;

    .book-cover {
      width: 60px;
      height: 90px;
      object-fit: cover;
      margin-right: 15px;
      border-radius: 4px;
    }

    .right {
      line-height: 24px;

      .book-author {
        color: #999;
        font-size: 13px;
      }
    }
  }
}

.delivery-options {
  padding: 10px 0;

  .delivery-option {
    margin-right: 30px;
    margin-bottom: 10px;
  }
}

.payment-options {
  padding: 10px 0;

  .payment-option {
    margin-right: 30px;
    margin-bottom: 10px;

    .payment-note {
      color: #ff4d4f;
      margin-left: 10px;
      font-size: 12px;
    }
  }
}

.total {
  padding: 10px 0;
  text-align: right;

  dl {
    display: inline-block;
    margin-left: 30px;
    line-height: 36px;
    color: #666;

    dt {
      display: inline-block;
      margin-right: 10px;
    }

    dd {
      display: inline-block;
      font-weight: 500;
    }
  }

  .free-note {
    color: #00b42a;
    font-size: 12px;
    margin-left: 5px;
  }

  .total-pay {
    margin-top: 15px;
    border-top: 1px dashed #eee;
    padding-top: 15px;

    .price {
      color: #ff4d4f;
      font-size: 18px;
      font-weight: bold;
    }
  }
}

.submit {
  text-align: right;
  padding: 30px 0;
  border-top: 1px solid #f5f5f5;

  .el-button--primary {
    width: 180px;
    height: 50px;
    font-size: 16px;
  }
}
</style>
