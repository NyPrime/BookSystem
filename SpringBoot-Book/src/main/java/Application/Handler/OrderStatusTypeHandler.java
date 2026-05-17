package Application.Handler; // 包路径需与实际项目一致

import Application.Pojo.OrderStatus; // 导入你的枚举类
import org.apache.ibatis.type.BaseTypeHandler;
import org.apache.ibatis.type.JdbcType;
import java.sql.CallableStatement;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/**
 * 自定义TypeHandler：处理OrderStatus枚举与数据库字符串的转换
 */
public class OrderStatusTypeHandler extends BaseTypeHandler<OrderStatus> {

    /**
     * 写操作（插入/更新时）：将Java枚举转换为数据库字段值
     * 场景：当执行insert/update时，MyBatis会调用此方法，将枚举转为数据库存储的字符串（如"未支付"）
     */
    @Override
    public void setNonNullParameter(PreparedStatement ps, int i, OrderStatus parameter, JdbcType jdbcType) throws SQLException {
        // parameter是Java中的枚举对象（如OrderStatus.UNPAID）
        // 将枚举的desc（"未支付"）写入数据库字段
        ps.setString(i, parameter.getDesc());
    }

    /**
     * 读操作（查询时）：从数据库字段值解析为Java枚举（通过列名获取）
     * 场景：执行select时，MyBatis从结果集按列名取到字符串（如"未支付"），调用此方法转为枚举
     */
    @Override
    public OrderStatus getNullableResult(ResultSet rs, String columnName) throws SQLException {
        // 从结果集获取数据库存储的字符串（如"未支付"）
        String desc = rs.getString(columnName);
        // 调用枚举的fromDesc方法，将字符串转为枚举（如"未支付" → OrderStatus.UNPAID）
        return OrderStatus.fromDesc(desc);
    }

    /**
     * 读操作（查询时）：从数据库字段值解析为Java枚举（通过列索引获取）
     * 作用与上面的方法一致，只是获取字段的方式是索引（如第3列）
     */
    @Override
    public OrderStatus getNullableResult(ResultSet rs, int columnIndex) throws SQLException {
        String desc = rs.getString(columnIndex);
        return OrderStatus.fromDesc(desc);
    }

    /**
     * 读操作（存储过程调用时）：从存储过程结果解析为枚举
     * 一般用不到，但必须重写（BaseTypeHandler抽象方法要求）
     */
    @Override
    public OrderStatus getNullableResult(CallableStatement cs, int columnIndex) throws SQLException {
        String desc = cs.getString(columnIndex);
        return OrderStatus.fromDesc(desc);
    }
}