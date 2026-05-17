package Application.Service;

import Application.Pojo.OrderDetail;
import Application.Pojo.OrderStatus;
import Application.Pojo.UserOrder;

import java.time.LocalDateTime;
import java.util.ArrayList;

public interface OrderService {
    //查询userID的订单
    public ArrayList<UserOrder> getOrderByUserID(int userID);

    //根据订单号查询订单
    public UserOrder getOrderByOrderID(long orderID);

    //查询某订单的详细内容
    public ArrayList<OrderDetail> getOrderDetailByOrderID(long orderID);

    //创建订单
    public long createOrder(UserOrder order, ArrayList<OrderDetail> details);

    //删除订单
    public int deleteOrder(long orderID);

    //更新订单状态
    public int updateOrderStatus(long orderID, OrderStatus orderStatus);

    //更新订单支付信息
    int updateOrderPayInfo(long orderID, OrderStatus orderStatus, LocalDateTime payTime, String alipayTradeNo);

}
