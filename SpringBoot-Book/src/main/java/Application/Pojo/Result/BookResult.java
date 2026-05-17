package Application.Pojo.Result;

public class BookResult {
    // 1. 用常量定义状态码，便于维护
    public static final int SUCCESS_CODE = 200;
    public static final int FAIL_CODE = 400;
    public static final int SERVER_ERROR_CODE = 500;

    private int code;
    private String message;
    private Object data;

    // 2. 添加默认构造方法（兼容部分序列化工具）
    public BookResult() {}

    private BookResult(int code, String message, Object data) {
        this.code = code;
        this.message = message;
        this.data = data;
    }

    // 3. 静态方法使用常量，而非硬编码
    public static BookResult success(Object data) {
        return new BookResult(SUCCESS_CODE, "操作成功", data);
    }

    public static BookResult success() {
        return new BookResult(SUCCESS_CODE, "操作成功", null);
    }

    public static BookResult fail(String message) {
        return new BookResult(FAIL_CODE, message, null);
    }

    public static BookResult serverError(String message) {
        return new BookResult(SERVER_ERROR_CODE, message, null);
    }

    // getter和setter不变...
    public int getCode() { return code; }
    public void setCode(int code) { this.code = code; }
    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }
    public Object getData() { return data; }
    public void setData(Object data) { this.data = data; }
}