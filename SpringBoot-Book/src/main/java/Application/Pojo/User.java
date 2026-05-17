package Application.Pojo;

public class User {
    private int userID;
    private String userName;
    private String userPassword;
    private String userType;


    public User() {
    }

    public User(int userID, String userName, String userPassword, String userType) {
        this.userID = userID;
        this.userName = userName;
        this.userPassword = userPassword;
        this.userType = userType;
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
     * @return userName
     */
    public String getUserName() {
        return userName;
    }

    /**
     * 设置
     * @param userName
     */
    public void setUserName(String userName) {
        this.userName = userName;
    }

    /**
     * 获取
     * @return userPassword
     */
    public String getUserPassword() {
        return userPassword;
    }

    /**
     * 设置
     * @param userPassword
     */
    public void setUserPassword(String userPassword) {
        this.userPassword = userPassword;
    }

    /**
     * 获取
     * @return userType
     */
    public String getUserType() {
        return userType;
    }

    /**
     * 设置
     * @param userType
     */
    public void setUserType(String userType) {
        this.userType = userType;
    }

    public String toString() {
        return "User{userID = " + userID + ", userName = " + userName + ", userPassword = " + userPassword + ", userType = " + userType + "}";
    }
}
