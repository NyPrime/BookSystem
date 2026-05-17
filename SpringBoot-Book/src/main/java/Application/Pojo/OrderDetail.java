package Application.Pojo;

import java.math.BigDecimal;

public class OrderDetail {
    private int detailID;
    private long orderID;
    private int bookID;
    private int bookNumber;
    private BigDecimal bookPrice;


    public OrderDetail() {
    }

    public OrderDetail(int detailID, long orderID, int bookID, int bookNumber, BigDecimal bookPrice) {
        this.detailID = detailID;
        this.orderID = orderID;
        this.bookID = bookID;
        this.bookNumber = bookNumber;
        this.bookPrice = bookPrice;
    }

    /**
     * 获取
     * @return detailID
     */
    public int getDetailID() {
        return detailID;
    }

    /**
     * 设置
     * @param detailID
     */
    public void setDetailID(int detailID) {
        this.detailID = detailID;
    }

    /**
     * 获取
     * @return orderID
     */
    public long getOrderID() {
        return orderID;
    }

    /**
     * 设置
     * @param orderID
     */
    public void setOrderID(long orderID) {
        this.orderID = orderID;
    }

    /**
     * 获取
     * @return bookID
     */
    public int getBookID() {
        return bookID;
    }

    /**
     * 设置
     * @param bookID
     */
    public void setBookID(int bookID) {
        this.bookID = bookID;
    }

    /**
     * 获取
     * @return bookNumber
     */
    public int getBookNumber() {
        return bookNumber;
    }

    /**
     * 设置
     * @param bookNumber
     */
    public void setBookNumber(int bookNumber) {
        this.bookNumber = bookNumber;
    }

    /**
     * 获取
     * @return bookPrice
     */
    public BigDecimal getBookPrice() {
        return bookPrice;
    }

    /**
     * 设置
     * @param bookPrice
     */
    public void setBookPrice(BigDecimal bookPrice) {
        this.bookPrice = bookPrice;
    }

    public String toString() {
        return "OrderDetail{detailID = " + detailID + ", orderID = " + orderID + ", bookID = " + bookID + ", bookNumber = " + bookNumber + ", bookPrice = " + bookPrice + "}";
    }
}
