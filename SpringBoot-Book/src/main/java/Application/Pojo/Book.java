package Application.Pojo;


import java.math.BigDecimal;

public class Book {
    private int bookID;
    private String bookName;
    private String bookAuthor;
    private BigDecimal bookPrice;
    private String bookType;
    private String bookImgUrl;


    public Book() {
    }

    public Book(int bookID, String bookName, String bookAuthor, BigDecimal bookPrice, String bookType, String bookImgUrl) {
        this.bookID = bookID;
        this.bookName = bookName;
        this.bookAuthor = bookAuthor;
        this.bookPrice = bookPrice;
        this.bookType = bookType;
        this.bookImgUrl = bookImgUrl;
    }

    /**
     * 获取
     *
     * @return bookID
     */
    public int getBookID() {
        return bookID;
    }

    /**
     * 设置
     *
     * @param bookID
     */
    public void setBookID(int bookID) {
        this.bookID = bookID;
    }

    /**
     * 获取
     *
     * @return bookName
     */
    public String getBookName() {
        return bookName;
    }

    /**
     * 设置
     *
     * @param bookName
     */
    public void setBookName(String bookName) {
        this.bookName = bookName;
    }

    /**
     * 获取
     *
     * @return bookAuthor
     */
    public String getBookAuthor() {
        return bookAuthor;
    }

    /**
     * 设置
     *
     * @param bookAuthor
     */
    public void setBookAuthor(String bookAuthor) {
        this.bookAuthor = bookAuthor;
    }

    /**
     * 获取
     *
     * @return bookPrice
     */
    public BigDecimal getBookPrice() {
        return bookPrice;
    }

    /**
     * 设置
     *
     * @param bookPrice
     */
    public void setBookPrice(BigDecimal bookPrice) {
        this.bookPrice = bookPrice;
    }

    /**
     * 获取
     *
     * @return bookType
     */
    public String getBookType() {
        return bookType;
    }

    /**
     * 设置
     *
     * @param bookType
     */
    public void setBookType(String bookType) {
        this.bookType = bookType;
    }

    /**
     * 获取
     *
     * @return bookImgUrl
     */
    public String getBookImgUrl() {
        return bookImgUrl;
    }

    /**
     * 设置
     *
     * @param bookImgUrl
     */
    public void setBookImgUrl(String bookImgUrl) {
        this.bookImgUrl = bookImgUrl;
    }

    public String toString() {
        return "Book{bookID = " + bookID + ", bookName = " + bookName + ", bookAuthor = " + bookAuthor + ", bookPrice = " + bookPrice + ", bookType = " + bookType + ", bookImgUrl = " + bookImgUrl + "}";
    }
}
