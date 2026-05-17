package Application.Pojo;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class UserOrder {
    private long orderID;
    private int userID;
    private LocalDateTime orderTime;
    private BigDecimal totalPrice;
    private OrderStatus orderStatus;
    private String orderAddress;
    private String userPhone;

    // 新增：支付相关字段
    private LocalDateTime payTime; // 支付时间
    private String alipayTradeNo; // 支付宝交易号

    public UserOrder() {
    }

    public UserOrder(long orderID, int userID, LocalDateTime orderTime, BigDecimal totalPrice, OrderStatus orderStatus, String orderAddress, String userPhone, LocalDateTime payTime, String alipayTradeNo) {
        this.orderID = orderID;
        this.userID = userID;
        this.orderTime = orderTime;
        this.totalPrice = totalPrice;
        this.orderStatus = orderStatus;
        this.orderAddress = orderAddress;
        this.userPhone = userPhone;
        this.payTime = payTime;
        this.alipayTradeNo = alipayTradeNo;
    }

    /**
     * 获取
     *
     * @return orderID
     */
    public long getOrderID() {
        return orderID;
    }

    /**
     * 设置
     *
     * @param orderID
     */
    public void setOrderID(long orderID) {
        this.orderID = orderID;
    }

    /**
     * 获取
     *
     * @return userID
     */
    public int getUserID() {
        return userID;
    }

    /**
     * 设置
     *
     * @param userID
     */
    public void setUserID(int userID) {
        this.userID = userID;
    }

    /**
     * 获取
     *
     * @return orderTime
     */
    public LocalDateTime getOrderTime() {
        return orderTime;
    }

    /**
     * 设置
     *
     * @param orderTime
     */
    public void setOrderTime(LocalDateTime orderTime) {
        this.orderTime = orderTime;
    }

    /**
     * 获取
     *
     * @return totalPrice
     */
    public BigDecimal getTotalPrice() {
        return totalPrice;
    }

    /**
     * 设置
     *
     * @param totalPrice
     */
    public void setTotalPrice(BigDecimal totalPrice) {
        this.totalPrice = totalPrice;
    }

    /**
     * 获取
     *
     * @return orderStatus
     */
    public OrderStatus getOrderStatus() {
        return orderStatus;
    }

    /**
     * 设置
     *
     * @param orderStatus
     */
    public void setOrderStatus(OrderStatus orderStatus) {
        this.orderStatus = orderStatus;
    }

    /**
     * 获取
     *
     * @return orderAddress
     */
    public String getOrderAddress() {
        return orderAddress;
    }

    /**
     * 设置
     *
     * @param orderAddress
     */
    public void setOrderAddress(String orderAddress) {
        this.orderAddress = orderAddress;
    }

    /**
     * 获取
     *
     * @return userPhone
     */
    public String getUserPhone() {
        return userPhone;
    }

    /**
     * 设置
     *
     * @param userPhone
     */
    public void setUserPhone(String userPhone) {
        this.userPhone = userPhone;
    }

    /**
     * 获取
     *
     * @return payTime
     */
    public LocalDateTime getPayTime() {
        return payTime;
    }

    /**
     * 设置
     *
     * @param payTime
     */
    public void setPayTime(LocalDateTime payTime) {
        this.payTime = payTime;
    }

    /**
     * 获取
     *
     * @return alipayTradeNo
     */
    public String getAlipayTradeNo() {
        return alipayTradeNo;
    }

    /**
     * 设置
     *
     * @param alipayTradeNo
     */
    public void setAlipayTradeNo(String alipayTradeNo) {
        this.alipayTradeNo = alipayTradeNo;
    }

    public String toString() {
        return "UserOrder{orderID = " + orderID + ", userID = " + userID + ", orderTime = " + orderTime + ", totalPrice = " + totalPrice + ", orderStatus = " + orderStatus + ", orderAddress = " + orderAddress + ", userPhone = " + userPhone + ", payTime = " + payTime + ", alipayTradeNo = " + alipayTradeNo + "}";
    }
}
