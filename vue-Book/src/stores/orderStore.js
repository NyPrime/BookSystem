import { defineStore } from "pinia";
import { ref } from "vue";
import { 
  deleteOrder, 
  getOrderByUserID, 
  getOrderByOrderID, 
  getOrderDetailByOrderID, 
  createOrder,
  updateOrderStatus,
  payOrder
} from "../apis/OrderApis";
import { useRouter } from "vue-router";
import { useUserStore } from "./userStore";
import { useCartStore } from "./cartStore";
import { ElMessage } from 'element-plus';

export const useOrderStore = defineStore("order", () => {
  const userStore = useUserStore();
  const cartStore = useCartStore();
  const router = useRouter();

  // 订单信息（与后端DTO严格匹配）
  const orderInfo = ref({
    userID: userStore.UserInfo?.userID || 0,
    orderTime: null,
    totalPrice: 0,
    orderStatus: "未支付" ,
    orderAddress: "",
    userPhone: "",
    details: [] // 订单详情列表
  });

  // 订单列表（用于缓存用户订单）
  const userOrders = ref([]);

  // 1. 从购物车选中商品初始化订单详情
  const InitOrderFromCart = () => {
    const selectedGoods = cartStore.cartList.filter(item => item.selected);

    if (selectedGoods.length === 0) {
      ElMessage.warning("请选择要购买的商品");
      return false;
    }

    // 转换购物车商品为订单详情
    const orderDetails = selectedGoods.map(goods => ({
      bookID: goods.bookID,
      bookNumber: goods.bookNumber,
      bookPrice: goods.bookPrice || (cartStore.bookMap[goods.bookID]?.bookPrice || 0)
    }));

    // 计算订单总价
    const totalPrice = selectedGoods.reduce((sum, goods) => {
      const price = goods.bookPrice || (cartStore.bookMap[goods.bookID]?.bookPrice || 0);
      return sum + (goods.bookNumber * price);
    }, 0);

    // 填充订单信息
    orderInfo.value = {
      userID: userStore.UserInfo?.userID || 0,
      orderTime: new Date().toISOString().slice(0, 19),
      totalPrice: Number(totalPrice.toFixed(2)),
      orderStatus: "未支付" ,
      orderAddress: "",
      userPhone: "",
      details: orderDetails
    };

    return true;
  };

  // 2. 创建订单
  const CreateOrder = async () => {
    if (!userStore.isLogin) {
      ElMessage.warning("请先登录");
      router.push("/login");
      return;
    }


    if (!orderInfo.value.orderAddress.trim()) {
      ElMessage.warning("请填写收货地址");
      return;
    }

    try {
      const res = await createOrder(orderInfo.value);

      if (res.code === 200) {
        const selectedGoods = cartStore.cartList.filter(item => item.selected);
        const selectedBookIds = selectedGoods.map(goods => goods.bookID);

        if (selectedBookIds.length > 0) {
          const deleteSuccess = await cartStore.batchDeleteBooks(selectedBookIds);
          if (!deleteSuccess) {
            ElMessage.warning("订单创建成功，但部分商品未从购物车移除，请手动清理");
          }
        }

        ElMessage.success("下单成功！");
        // 跳转到支付页时携带订单ID
        router.push(`/pay?orderID=${res.data}`);
        ResetOrderInfo();
      } else {
        ElMessage.error(`下单失败：${res.message || "未知错误"}`);
      }
    } catch (error) {
      console.error("创建订单异常：", error);
      ElMessage.error("网络异常，下单失败");
    }
  };

  // 3. 重置订单信息
  const ResetOrderInfo = () => {
    orderInfo.value = {
      userID: userStore.UserInfo?.userID || 0,
      orderTime: null,
      totalPrice: 0,
      orderStatus: "未支付" ,
      orderAddress: "",
      userPhone: "",
      details: []
    };
  };

  // 4. 查询用户订单列表并缓存
  const FetchOrdersByUser = async () => {
    if (!userStore.isLogin) return [];
    try {
      const res = await getOrderByUserID(userStore.UserInfo.userID);
      console.log("获取用户订单列表：", res);
      userOrders.value = res.data || [];
      return userOrders.value;
    } catch (error) {
      console.error("查询订单列表失败：", error);
      ElMessage.error("获取订单列表失败");
      return [];
    }
  };

  // 5. 查询订单详情
  const FetchOrderDetail = async (orderID) => {
    try {
      const res = await getOrderDetailByOrderID(orderID);
      console.log(`[FetchOrderDetail] 接口返回：`, res); // 新增调试日志
      if (res.code !== 200) {
        ElMessage.error(`查询订单详情失败：${res.message}`);
        return null;
      }
      return res.data || null;
    } catch (error) {
      console.error(`查询订单[${orderID}]详情异常：`, error);
      ElMessage.error("获取订单详情失败");
      return null;
    }
  };

  // 6. 获取订单信息
  const FetchOrder = async (orderID) => {
    try {
      const res = await getOrderByOrderID(orderID);
      console.log(`[FetchOrder] 接口返回：`, res); // 新增调试日志
      if (res.code !== 200) {
        ElMessage.error(`查询订单失败：${res.message}`);
        return null;
      }
      return res.data || null;
    } catch (error) {
      console.error(`查询订单[${orderID}]异常：`, error);
      ElMessage.error("获取订单失败");
      return null;
    }
  };

  // 7. 取消订单（更新状态为已取消）
  const CancelOrder = async (orderID) => {
    try {
      // 调用修改状态API，更新为"已取消"
      const res = await updateOrderStatus({
        orderID,
        orderStatus: "已取消" 
      });

      if (res.code === 200) {
        ElMessage.success("订单已取消");
        // 刷新订单列表
        await FetchOrdersByUser();
        return true;
      } else {
        ElMessage.error(`取消失败：${res.message || "未知错误"}`);
        return false;
      }
    } catch (error) {
      console.error(`取消订单[${orderID}]异常：`, error);
      ElMessage.error("取消订单失败");
      return false;
    }
  };

  // 8. 支付订单
  const PayOrder = async (orderID) => {
    // 1. 前置校验：orderID是否存在
    if (!orderID) {
      ElMessage.warning("订单ID不存在，无法发起支付");
      return false;
    }
    console.log(`开始支付订单：orderID=${orderID}`);

    // 2. 显示加载中，提升用户感知
    const loading = ElLoading.service({
      lock: true,
      text: "正在跳转到支付页面...",
      background: "rgba(255, 255, 255, 0.7)"
    });

    try {
      // 3. 调用封装的支付接口，获取HTML表单
      const html = await payOrder(orderID, {
        transformResponse: [(data) => data] // 保留原始HTML不处理
      });

      // 4. 校验HTML是否有效
      if (!html || typeof html !== "string" || !html.includes("<form")) {
        throw new Error("后端返回无效的支付表单，请检查接口");
      }

      // 5. 渲染HTML并触发跳转
      const tempDiv = document.createElement("div");
      tempDiv.style.display = "none"; // 隐藏临时表单
      tempDiv.innerHTML = html;
      document.body.appendChild(tempDiv);

      // 手动触发表单提交（兼容部分浏览器不自动执行script的情况）
      const form = tempDiv.querySelector("form");
      if (form) {
        form.submit();
        console.log(`支付表单已提交，跳转到支付宝`);
        return true;
      } else {
        throw new Error("支付表单中未找到<form>元素");
      }

    } catch (error) {
      // 6. 错误处理：详细日志+用户提示
      console.error(`支付失败：`, error);
      ElMessage.error(`支付失败：${error.message || "网络异常，请重试"}`);
      return false;
    } finally {
      // 7. 无论成功失败，关闭加载
      loading.close();
      // 移除临时DOM（即使跳转失败也清理）
      const tempDiv = document.querySelector("div[style*='display: none']");
      if (tempDiv) {
        document.body.removeChild(tempDiv);
      }
    }
  };

  // 9. 卖家发货（更新状态为已发货）- 管理员/卖家功能
  const ShipOrder = async (orderID) => {
    try {
      const res = await updateOrderStatus({
        orderID,
        orderStatus: "已发货" 
      });

      if (res.code === 200) {
        ElMessage.success("订单已发货");
        await FetchOrdersByUser();
        return true;
      } else {
        ElMessage.error(`发货失败：${res.message || "未知错误"}`);
        return false;
      }
    } catch (error) {
      console.error(`订单[${orderID}]发货异常：`, error);
      ElMessage.error("发货操作失败");
      return false;
    }
  };

  // 10. 确认收货（更新状态为已签收）
  const ConfirmReceipt = async (orderID) => {
    try {
      const res = await updateOrderStatus({
        orderID,
        orderStatus: "已签收" 
      });

      if (res.code === 200) {
        ElMessage.success("已确认收货");
        await FetchOrdersByUser();
        return true;
      } else {
        ElMessage.error(`确认失败：${res.message || "未知错误"}`);
        return false;
      }
    } catch (error) {
      console.error(`订单[${orderID}]确认收货异常：`, error);
      ElMessage.error("确认收货失败");
      return false;
    }
  };

  // 11. 删除订单（从数据库中彻底删除）
  const DeleteOrder = async (orderID) => {
    // 1. 参数校验
    if (!orderID || orderID <= 0) {
      ElMessage.warning("订单ID无效，无法删除");
      return false;
    }

    try {
      // 2. 调用删除接口
      const res = await deleteOrder(orderID);
      
      // 3. 处理接口响应
      if (res.code === 200) {
        ElMessage.success("订单已成功删除");
        // 4. 刷新订单列表（保持本地缓存与后端一致）
        await FetchOrdersByUser();
        return true;
      } else {
        ElMessage.error(`删除失败：${res.message || "未知错误"}`);
        return false;
      }
    } catch (error) {
      // 5. 捕获网络异常
      console.error(`删除订单[${orderID}]异常：`, error);
      ElMessage.error("网络异常，删除订单失败");
      return false;
    }
  };

  return {
    orderInfo,
    userOrders,
    InitOrderFromCart,
    CreateOrder,
    FetchOrdersByUser,
    FetchOrderDetail,
    FetchOrder,
    CancelOrder,
    PayOrder,       // 支付订单（未支付→待发货）
    ShipOrder,      // 卖家发货（待发货→已发货）
    ConfirmReceipt, // 确认收货（已发货→已签收）
    ResetOrderInfo,
    DeleteOrder,
  };
});
    