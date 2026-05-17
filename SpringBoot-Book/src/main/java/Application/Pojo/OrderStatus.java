package Application.Pojo;

import com.fasterxml.jackson.annotation.JsonValue; // 如需JSON序列化，需导入此依赖
import java.util.HashMap;
import java.util.Map;

// 1. 改为public，确保其他包可访问（核心问题！之前默认package-private可能导致外部无法引用）
public enum OrderStatus {
    // 2. 状态定义（保持与数据库ENUM一致）
    UNPAID("未支付"),    // 对应数据库 '未支付'
    PAID("待发货"),      // 对应数据库 '待发货'
    SHIPPED("已发货"),   // 对应数据库 '已发货'
    COMPLETED("已签收"), // 对应数据库 '已签收'
    CANCELLED("已取消"); // 对应数据库 '已取消'

    // 3. 状态描述（与数据库存储的字符串一致）
    private final String desc;

    // 4. 构造方法（枚举构造必须私有，默认private可省略）
    OrderStatus(String desc) {
        this.desc = desc;
    }

    // 5. 提供获取描述的方法（供前端展示或日志输出）
    public String getDesc() {
        return desc;
    }

    // 6. 解决JSON序列化问题：返回desc而非枚举名（如接口返回"未支付"而非"UNPAID"）
    @JsonValue
    public String toJson() {
        return desc;
    }

    // 7. 优化fromDesc方法：缓存映射关系，避免频繁遍历；处理null值
    private static final Map<String, OrderStatus> DESC_MAP = new HashMap<>();

    // 静态块初始化缓存（仅执行一次，提升性能）
    static {
        for (OrderStatus status : values()) {
            DESC_MAP.put(status.desc, status);
        }
    }

    /**
     * 从数据库状态字符串解析枚举（核心ORM映射方法）
     * @param desc 数据库存储的状态字符串（如"未支付"）
     * @return 对应的枚举，若为null或无效值返回null（避免直接抛异常，方便业务处理）
     */
    public static OrderStatus fromDesc(String desc) {
        if (desc == null) {
            return null; // 处理null值，避免NPE
        }
        return DESC_MAP.get(desc); // 从缓存获取，性能更优
    }

    // 8. 重写toString，方便日志打印（默认打印枚举名，改为打印描述）
    @Override
    public String toString() {
        return desc;
    }
}