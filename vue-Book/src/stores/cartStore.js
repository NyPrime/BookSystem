import { ElMessage } from "element-plus";
import { defineStore } from "pinia";
import { ref, computed, watch } from "vue";
import { useRouter } from 'vue-router';
import { useUserStore } from "./userStore";
import { getCartById, insertCart, deleteGood, clearCart, incrementCart, decrementCart } from "../apis/CartApis";

export const useCartStore = defineStore("cart", () => {
  const router = useRouter();
  const userStore = useUserStore();
  const isLogin = computed(() => userStore.UserInfo.token); 
  const cartList = ref([]); // 购物车列表（每项含bookID、bookNumber、selected等）
  const bookMap = ref({}); // 图书详情映射
  const isLoading = ref(false); // 加载状态
  const selectedGoods = ref([]); // 存储已选定的商品

  // 监听cartList变化，自动更新已选商品
  watch(
    () => cartList.value,
    (newCartList) => {
      selectedGoods.value = newCartList.filter(item => item.selected);
      console.log('selectedGood的watch监听结果为：', selectedGoods.value)
    },
    { deep: true },
    
  );

  // 设置图书详情映射
  const setBookMap = (map) => {
    bookMap.value = map;
  };

  // 1. 计算购物车商品总数量（按种类）
  const totalItemCount = computed(() => cartList.value.length);

  // 2. 计算购物车商品总件数（按数量累加）
  const totalGoodsCount = computed(() => {
    return cartList.value.reduce((sum, item) => sum + (item.bookNumber || 1), 0);
  });

  // 3. 计算购物车总价
  const totalPrice = computed(() => {
    return cartList.value.reduce((sum, item) => {
      const book = bookMap.value[item.bookID] || {};
      const price = Number(book.bookPrice) || 0;
      return sum + price * (item.bookNumber || 1);
    }, 0).toFixed(2);
  });

  // 4. 检查购物车是否为空
  const isEmpty = computed(() => cartList.value.length === 0);

  // 5. 计算已选商品数量（注意：与orderStore中选中逻辑匹配，用item.selected）
  const selectedCount = computed(() => {
    return selectedGoods.value.reduce((sum, item) => {
      return sum + (item.bookNumber || 1);
    }, 0);
  });

  // 6. 计算已选商品总价
  const selectedPrice = computed(() => {
    return selectedGoods.value.reduce((sum, item) => {
      const book = bookMap.value[item.bookID] || {};
      const price = Number(book.bookPrice) || 0;
      return sum + price * (item.bookNumber || 1);
    }, 0).toFixed(2);
  });

  // 7. 检查是否全选
  const isAll = computed({
    get() {
      return cartList.value.length > 0 && cartList.value.every(item => item.selected);
    },
    set(value) {
      allCheck(value);
    }
  });

  // 8. 刷新购物车
  const UpdateNewCart = async (userID) => {
    if (!userID) return;
    isLoading.value = true;
    try {
      const res = await getCartById(userID);
      // 确保每个商品都有selected属性，默认为false
      cartList.value = (res.data || []).map(item => ({
        ...item,
        selected: item.selected !== undefined ? item.selected : false
      }));
    } catch (error) {
      ElMessage.error("获取购物车失败");
      console.error("购物车刷新异常：", error);
    } finally {
      isLoading.value = false;
    }
  };

  // 9. 添加购物车
  const InsertCart = async (bookID) => {
    if (isLogin.value) {
      try {
        const userID = userStore.UserInfo.userID;
        const existingItem = cartList.value.find(item => item.bookID === bookID);
        if (existingItem) {
          await incrementCart(userID, bookID);
          ElMessage.success("商品数量已增加");
        } else {
          await insertCart({ userID, bookID });
          ElMessage.success("商品已添加到购物车");
        }
        await UpdateNewCart(userID);
      } catch (error) {
        ElMessage.error("操作失败，请重试");
        console.error("购物车操作异常：", error);
      }
    } else {
      ElMessage.warning("请先登录");
      router.push('/login');
    }
  };

  // 10. 单个删除商品
  const DeleteGood = async (bookID) => {
    if (isLogin.value) {
      try {
        await deleteGood(userStore.UserInfo.userID, bookID);
        await UpdateNewCart(userStore.UserInfo.userID);
        ElMessage.success("商品已删除");
        return true; // 返回删除成功状态
      } catch (error) {
        ElMessage.error("删除失败，请重试");
        console.error("删除商品异常：", error);
        return false; // 返回删除失败状态
      }
    } else {
      ElMessage.warning("请先登录");
      router.push('/login');
      return false;
    }
  };

  // 11. 批量删除商品
  const batchDeleteBooks = async (bookIDs) => {
    // 校验登录状态
    if (!isLogin.value) {
      ElMessage.warning("请先登录");
      router.push('/login');
      return false;
    }

    // 校验bookIDs非空
    if (!bookIDs || bookIDs.length === 0) {
      ElMessage.warning("没有选中的商品");
      return false;
    }

    try {
      // 循环调用单个删除方法（基于现有DeleteGood，无需重复开发）
      let allSuccess = true;
      for (const bookID of bookIDs) {
        const success = await DeleteGood(bookID);
        if (!success) allSuccess = false; // 记录是否有删除失败的商品
      }

      // 刷新购物车（确保前端数据与后端一致）
      await UpdateNewCart(userStore.UserInfo.userID);

      if (allSuccess) {
        ElMessage.success(`已成功删除${bookIDs.length}件商品`);
      } else {
        ElMessage.warning(`部分商品删除失败，请检查`);
      }
      return allSuccess;
    } catch (error) {
      console.error("批量删除商品异常：", error);
      ElMessage.error("批量删除失败，请重试");
      return false;
    }
  };

  // 12. 清空购物车
  const ClearCart = async () => {
    if (isLogin.value) {
      try {
        await clearCart(userStore.UserInfo.userID);
        cartList.value = [];
        ElMessage.success("购物车已清空");
      } catch (error) {
        ElMessage.error("清空失败，请重试");
        console.error("清空购物车异常：", error);
      }
    } else {
      ElMessage.warning("请先登录");
      router.push('/login');
    }
  };

  // 13. 商品数量增加
  const handleIncrement = async (bookID) => {
    if (!isLogin.value) {
      ElMessage.warning("请先登录");
      router.push('/login');
      return;
    }
    isLoading.value = true;
    try {
      const userID = userStore.UserInfo.userID;
      await incrementCart(userID, bookID);
      await UpdateNewCart(userID);
      ElMessage.success("数量已增加");
    } catch (error) {
      ElMessage.error("增加失败，请重试");
      console.error("增加数量异常：", error);
    } finally {
      isLoading.value = false;
    }
  };

  // 14. 商品数量减少
  const handleDecrement = async (bookID) => {
    if (!isLogin.value) {
      ElMessage.warning("请先登录");
      router.push('/login');
      return;
    }
    const item = cartList.value.find(item => item.bookID === bookID);
    if (item?.bookNumber <= 1) {
      ElMessage.warning("数量不能少于1");
      return;
    }
    isLoading.value = true;
    try {
      const userID = userStore.UserInfo.userID;
      await decrementCart(userID, bookID);
      await UpdateNewCart(userID);
      ElMessage.success("数量已减少");
    } catch (error) {
      ElMessage.error("减少失败，请重试");
      console.error("减少数量异常：", error);
    } finally {
      isLoading.value = false;
    }
  };

  // 15. 单选/全选（与orderStore中的选中逻辑匹配，用item.selected）
  const singleCheck = (bookID, selected) => {
    const item = cartList.value.find(item => item.bookID === bookID);
    if (item) item.selected = selected;
  };

  const allCheck = (selected) => {
    cartList.value.forEach(item => item.selected = selected);
  };

  // 16. 准备结算，跳转到结算页面
  const goToCheckout = () => {
    // 检查是否有选中商品
    if (selectedGoods.value.length === 0) {
      ElMessage.warning('请选择要购买的商品');
      return false;
    }
  
    // 跳转到结算页
    router.push('/checkout');
    return true;
  };

  return {
    cartList,
    bookMap,
    selectedGoods, // 新增：已选定商品
    setBookMap,
    isLoading,
    // 计算属性
    totalItemCount,
    totalGoodsCount,
    totalPrice,
    isEmpty,
    selectedCount,
    selectedPrice,
    isAll, // 新增：全选状态
    // 选中相关
    singleCheck,
    allCheck,
    // 方法
    UpdateNewCart,
    InsertCart,
    DeleteGood,
    batchDeleteBooks, 
    ClearCart,
    handleIncrement,
    handleDecrement,
    goToCheckout, //跳转结算页方法
  };
});
