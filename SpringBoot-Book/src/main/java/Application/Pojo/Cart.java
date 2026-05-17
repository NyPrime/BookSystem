package Application.Pojo;

public class Cart {
    private int userID;
    private int bookID;
    private int bookNumber;


    public Cart() {
    }

    public Cart(int userID, int bookID, int bookNumber) {
        this.userID = userID;
        this.bookID = bookID;
        this.bookNumber = bookNumber;
    }

    /**
     * 获取
     * @return userID
     */
    public int getUserID() {
        return userID;
    }

    /**
     * 设置
     * @param userID
     */
    public void setUserID(int userID) {
        this.userID = userID;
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

    public String toString() {
        return "Cart{userID = " + userID + ", bookID = " + bookID + ", bookNumber = " + bookNumber + "}";
    }
}
