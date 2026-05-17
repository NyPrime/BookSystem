import httpInstance from '@/utils/https'; // 导入你的axios封装实例

// 1. 获取购物车列表
export const getCartById = (userID) => {
  return httpInstance({
    url: '/cart/getCartById', // 相对路径
    method: 'GET',
    params: { userID }
  });
};

// 2. 添加图书到购物车
export const insertCart = ({ userID, bookID, bookNumber = 1 }) => {
  return httpInstance({
    url: `/cart/insertCart/${userID}/${bookID}/${bookNumber}`, // 相对路径，自动拼接为http://localhost:9090/carts/insertCart
    method: 'POST',
  });
};

// 3. 购物车商品数量加一
export const incrementCart = (userID, bookID) => {
  return httpInstance({
    url: `/cart/incrementCart`, // 动态路径参数
    method: 'PUT',
    params: { userID, bookID },
  });
};

// 4. 购物车商品数量减一
export const decrementCart = (userID, bookID) => {
  return httpInstance({
    url: `/cart/decrementCart`, // 动态路径参数
    method: 'PUT',
    params: { userID, bookID },
  });
};


// 5. 删除单个购物车商品
export const deleteGood = (userID,bookID) => {
  return httpInstance({
    url: `/cart/deleteGood/${userID}/${bookID}`,
    method: 'DELETE'
  });
};

// 6. 清空购物车
export const clearCart = (userID) => {
  return httpInstance({
    url: `/cart/deleteCart/${userID}`,
    method: 'DELETE'
  });
};