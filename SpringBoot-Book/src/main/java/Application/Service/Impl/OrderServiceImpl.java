package Application.Service.Impl;

import Application.Mapper.OrderMapper;
import Application.Pojo.OrderDetail;
import Application.Pojo.OrderStatus;
import Application.Pojo.UserOrder;
import Application.Service.OrderService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import java.time.LocalDateTime;
import java.util.ArrayList;

// 标记为Service组件，交由Spring管理
@Service
public class OrderServiceImpl implements OrderService {

    // 注入OrderMapper（构造注入，避免空指针，推荐方式）
    private final OrderMapper orderMapper;

    public OrderServiceImpl(OrderMapper orderMapper) {
        this.orderMapper = orderMapper;
    }


    /**
     * 根据用户ID查询订单列表
     */
    @Override
    public ArrayList<UserOrder> getOrderByUserID(int userID) {
        // 直接调用Mapper查询，返回用户的所有订单
        return orderMapper.getOrderByUserID(userID);
    }


    /**
     * 根据订单ID查询单个订单
     */
    @Override
    public UserOrder getOrderByOrderID(long orderID) {
        // 调用Mapper查询单个订单详情
        return orderMapper.getOrderByOrderID(orderID);
    }


    /**
     * 根据订单ID查询订单详情
     */
    @Override
    public ArrayList<OrderDetail> getOrderDetailByOrderID(long orderID) {
        // 调用Mapper查询该订单的所有商品详情
        return orderMapper.getOrderDetailByOrderID(orderID);
    }



    /**
     * 创建订单
     */
    @Override
    @Transactional(rollbackFor = Exception.class) // 发生任何异常都回滚
    public long createOrder(UserOrder order, ArrayList<OrderDetail> details) {
        // 1. 校验参数（确保 userPhone 非空，可选）
        if (order.getUserPhone() == null || order.getUserPhone().trim().isEmpty()) {
            throw new IllegalArgumentException("用户手机号不能为空");
        }

        // 2. 插入主订单（自动回填 orderID）
        int mainRows = orderMapper.insertOrder(order);
        if (mainRows != 1) {
            throw new RuntimeException("主订单插入失败");
        }

        // 3. 绑定订单详情（原有逻辑，无需改动）
        long orderID = order.getOrderID();
        for (OrderDetail detail : details) {
            detail.setOrderID(orderID);
        }

        // 4. 插入订单详情
        int detailRows = orderMapper.insertOrderDetail(details);
        if (detailRows != details.size()) {
            throw new RuntimeException("订单详情插入失败");
        }

        return orderID;
    }



    /**
     * 删除订单（含详情），添加事务保证原子性
     */
    @Override
    @Transactional // 关键：事务注解，确保删除详情和主表要么同时成功，要么同时回滚
    public int deleteOrder(long orderID) {
        // 步骤1：先删除该订单的所有详情（子表）
        int detailRows = orderMapper.deleteOrderDetail(orderID);

        // 步骤2：再删除主订单（父表）
        int mainRows = orderMapper.deleteOrder(orderID);

        // 返回总删除行数（详情数+主订单数）
        return detailRows + mainRows;
    }

    /**
     * 更新订单状态（“未支付”、“待发货”、“已发货”、“已签收”、“”已取消“）
     */
    @Override
    public int updateOrderStatus(long orderID, OrderStatus orderStatus) {
        return orderMapper.updateOrderStatus(orderID, orderStatus);
    }

    /**
     * 更新订单支付信息
     */
    // 实现更新支付信息方法
    @Override
    @Transactional(rollbackFor = Exception.class)
    public int updateOrderPayInfo(long orderID, OrderStatus orderStatus, LocalDateTime payTime, String alipayTradeNo) {
        return orderMapper.updateOrderPayInfo(orderID, orderStatus, payTime, alipayTradeNo);
    }
}