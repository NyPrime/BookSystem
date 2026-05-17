import httpInstance from "@/utils/https";

//根据用户id查询订单
export const getOrderByUserID = (userID) =>{
    return httpInstance({
        url: `/order/getOrderByUserID/${userID}`,
        method: 'get',
    })
}

//根据订单id查询订单
export const getOrderByOrderID = (orderID) => {
    return httpInstance({
        url: `/order/getOrderByOrderID/${orderID}`,
        method: 'get',
    })
}

//根据订单id查询订单详情
export const getOrderDetailByOrderID = (orderID) => {
    return httpInstance({
        url: `/order/getOrderDetailByOrderID/${orderID}`,
        method: 'get',
    })
}

//创建订单
export const createOrder = (orderDTO) => {
    return httpInstance({
        url: '/order/createOrder',
        method: 'post',
        data: orderDTO
    })
}

//删除订单
export const deleteOrder = (orderID) => {
    return httpInstance({
        url: `/order/deleteOrder/${orderID}`,
        method: 'delete',
    })

}

//修改订单状态（未支付、待发货、已发货、已签收、已取消）
export const updateOrderStatus = (orderDTO) => {
    return httpInstance({
        url: '/order/updateOrderStatus',
        method: 'put',
        data: orderDTO
    })
}

// 支付订单：支持传入自定义axios配置（如transformResponse）
export const payOrder = (orderID, customConfig = {}) => {
  if (!orderID) {
    return Promise.reject(new Error("订单ID不能为空"));
  }
  return httpInstance({
    url: `/alipay/pay?orderID=${orderID}`,
    method: "get",
    ...customConfig 
  });
};

//关闭交易
export const closeOrder = (orderID) => {
  if (!orderID) {
    return Promise.reject(new Error("订单ID不能为空"));
  }
  return httpInstance({
    url: `/alipay/closeTrade?orderID=${orderID}`,
    method: "get",
  });
};
