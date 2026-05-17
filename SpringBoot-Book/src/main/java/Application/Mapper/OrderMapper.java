package Application.Mapper;

import Application.Handler.OrderStatusTypeHandler;
import Application.Pojo.OrderDetail;
import Application.Pojo.OrderStatus;
import Application.Pojo.UserOrder;
import org.apache.ibatis.annotations.*;

import java.time.LocalDateTime;
import java.util.ArrayList;

@Mapper
public interface OrderMapper {

    // 用户订单部分(user_order)
    // 查询User_ID的订单
    @Select("select * from user_order where User_ID = #{userID}")
    @Results({
            @Result(column = "Order_ID", property = "orderID"),
            @Result(column = "User_ID", property = "userID"),
            @Result(column = "Order_Time", property = "orderTime"),
            @Result(column = "Total_Price", property = "totalPrice"),
            @Result(
                    column = "Order_Status",
                    property = "orderStatus",
                    typeHandler = OrderStatusTypeHandler.class // 处理器全路径（包名+类名）
            ),
            @Result(column = "Order_Address", property = "orderAddress"),
            @Result(column = "User_Phone", property = "userPhone"),
            @Result(column = "pay_time", property = "payTime"), // 新增：支付时间映射
            @Result(column = "alipay_trade_no", property = "alipayTradeNo")
    })
    public ArrayList<UserOrder> getOrderByUserID(@Param("userID") int userID);

    // 根据订单号查询订单
    @Select("select * from user_order where Order_ID = #{orderID}")
    @Results({
            @Result(column = "Order_ID", property = "orderID"),
            @Result(column = "User_ID", property = "userID"),
            @Result(column = "Order_Time", property = "orderTime"),
            @Result(column = "Total_Price", property = "totalPrice"),
            @Result(
                    column = "Order_Status",
                    property = "orderStatus",
                    typeHandler = OrderStatusTypeHandler.class // 处理器全路径（包名+类名）
            ),
            @Result(column = "Order_Address", property = "orderAddress"),
            @Result(column = "User_Phone", property = "userPhone"),
            @Result(column = "pay_time", property = "payTime"), // 新增：支付时间映射
            @Result(column = "alipay_trade_no", property = "alipayTradeNo")
    })
    public UserOrder getOrderByOrderID(@Param("orderID") long orderID);

    //创建订单
    @Insert("insert into user_order (User_ID, Order_Time, Total_Price, Order_Status, Order_Address, User_Phone) " +
            "values (#{userID}, #{orderTime}, #{totalPrice}, #{orderStatus.desc}, #{orderAddress}, #{userPhone})")
    @Options(useGeneratedKeys = true, keyProperty = "orderID", keyColumn = "Order_ID")
    public int insertOrder(UserOrder order);

    //删除订单
    @Delete("DELETE FROM user_order WHERE Order_ID = #{orderID}")
    public int deleteOrder(@Param("orderID") long orderID);


    //----------------------------------------------------------------------------------------------------------------------------


    //详细订单部分(order_detail)
    // 查询某订单的详细内容
    @Select("select * from order_detail where Order_ID = #{orderID}")
    @Results({
            @Result(column = "Detail_ID", property = "detailID"),
            @Result(column = "Order_ID", property = "orderID"),
            @Result(column = "Book_ID", property = "bookID"),
            @Result(column = "Book_Number", property = "bookNumber"),
            @Result(column = "Book_Price", property = "bookPrice")
    })
    public ArrayList<OrderDetail> getOrderDetailByOrderID(@Param("orderID") long orderID);

    // 为订单添加详情
    @Insert("<script>" +
            "insert into order_detail (Order_ID, Book_ID, Book_Number, Book_Price) " +
            "values " +
            "<foreach collection='details' item='d' separator=','>" +
            "(#{d.orderID}, #{d.bookID}, #{d.bookNumber}, #{d.bookPrice})" +
            "</foreach>" +
            "</script>")
    public int insertOrderDetail(@Param("details") ArrayList<OrderDetail> details);

    // 删除订单的详细内容
    @Delete("DELETE FROM order_detail WHERE Order_ID = #{orderID}")
    public int deleteOrderDetail(@Param("orderID") long orderID);

    //更新订单状态
    @Update("UPDATE user_order SET Order_Status = #{orderStatus.desc} WHERE Order_ID = #{orderID}")
    public int updateOrderStatus(@Param("orderID") long orderID, @Param("orderStatus") OrderStatus orderStatus);

    // 3. 新增：更新订单支付信息（状态、支付时间、支付宝交易号）
    @Update("UPDATE user_order " +
            "SET Order_Status = #{orderStatus.desc}, " +
            "    pay_time = #{payTime}, " +
            "    alipay_trade_no = #{alipayTradeNo} " +
            "WHERE Order_ID = #{orderID}")
    int updateOrderPayInfo(
            @Param("orderID") long orderID,
            @Param("orderStatus") OrderStatus orderStatus,
            @Param("payTime") LocalDateTime payTime,
            @Param("alipayTradeNo") String alipayTradeNo
    );

}
