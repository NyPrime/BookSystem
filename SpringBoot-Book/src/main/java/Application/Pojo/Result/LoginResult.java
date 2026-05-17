package Application.Pojo.Result;

import Application.Pojo.User;

// 统一响应体
// 统一响应结果（非泛型，直接定义返回的字段）
public class LoginResult {
    private int code; // 状态码：200成功，400失败
    private String message; // 提示信息
    private String token; // Token字符串（登录成功时返回）
    private User userInfo; // 用户信息（登录成功时返回）

    // 静态方法：快速创建成功响应（带Token和用户信息）
    public static LoginResult success(String token, User userInfo) {
        return new LoginResult(200, "登录成功", token, userInfo);
    }

    // 静态方法：快速创建失败响应
    public static LoginResult fail(String message) {
        return new LoginResult(400, message, null, null);
    }

    public LoginResult() {
    }

    public LoginResult(int code, String message, String token, User userInfo) {
        this.code = code;
        this.message = message;
        this.token = token;
        this.userInfo = userInfo;
    }

    /**
     * 获取
     * @return code
     */
    public int getCode() {
        return code;
    }

    /**
     * 设置
     * @param code
     */
    public void setCode(int code) {
        this.code = code;
    }

    /**
     * 获取
     * @return message
     */
    public String getMessage() {
        return message;
    }

    /**
     * 设置
     * @param message
     */
    public void setMessage(String message) {
        this.message = message;
    }

    /**
     * 获取
     * @return token
     */
    public String getToken() {
        return token;
    }

    /**
     * 设置
     * @param token
     */
    public void setToken(String token) {
        this.token = token;
    }

    /**
     * 获取
     * @return userInfo
     */
    public User getUserInfo() {
        return userInfo;
    }

    /**
     * 设置
     * @param userInfo
     */
    public void setUserInfo(User userInfo) {
        this.userInfo = userInfo;
    }

    public String toString() {
        return "LoginResult{code = " + code + ", message = " + message + ", token = " + token + ", userInfo = " + userInfo + "}";
    }
}
