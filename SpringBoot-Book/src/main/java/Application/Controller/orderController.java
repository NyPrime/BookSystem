package Application.Controller;

import Application.Pojo.OrderStatus;
import Application.Pojo.Result.BookResult;
import Application.Pojo.OrderDetail;
import Application.Pojo.UserOrder;
import Application.Service.OrderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/order")
@CrossOrigin(origins = "http://localhost:5173/") // 允许前端跨域请求
public class orderController {

    @Autowired
    private OrderService orderService;

    /**
     * 1. 根据用户ID查询订单列表
     * 前端调用示例：GET http://localhost:8080/order/getOrderByUserID/1000000
     */
    @GetMapping("/getOrderByUserID/{userID}")
    public BookResult getOrderByUserID(@PathVariable int userID) {
        try {
            ArrayList<UserOrder> orders = orderService.getOrderByUserID(userID);
            return BookResult.success(orders);
        } catch (Exception e) {
            return BookResult.fail("查询用户订单失败：" + e.getMessage());
        }
    }


    /**
     * 2. 根据订单ID查询单个订单
     * 前端调用示例：GET http://localhost:8080/order/getOrderByOrderID/1000001
     */
    @GetMapping("/getOrderByOrderID/{orderID}")
    public BookResult getOrderByOrderID(@PathVariable long orderID) {
        try {
            UserOrder order = orderService.getOrderByOrderID(orderID);
            if (order == null) {
                return BookResult.fail("订单不存在");
            }
            return BookResult.success(order);
        } catch (Exception e) {
            return BookResult.fail("查询订单详情失败：" + e.getMessage());
        }
    }


    /**
     * 3. 根据订单ID查询订单商品详情
     * 前端调用示例：GET http://localhost:8080/order/getOrderDetailByOrderID/1000001
     */
    @GetMapping("/getOrderDetailByOrderID/{orderID}")
    public BookResult getOrderDetailByOrderID(@PathVariable long orderID) {
        try {
            ArrayList<OrderDetail> details = orderService.getOrderDetailByOrderID(orderID);
            return BookResult.success(details);
        } catch (Exception e) {
            return BookResult.fail("查询订单商品详情失败：" + e.getMessage());
        }
    }


    /**
     * 4. 创建新订单（包含主订单和详情）
     * 前端调用示例：POST http://localhost:8080/order/createOrder
     * 请求体示例：
     * {
     * "userID": 1001,
     * "orderTime": "2025-08-13T16:30:00",
     * "totalPrice": 199.98,
     * "orderStatus": {"desc": "未支付"},
     * "orderAddress": "北京市朝阳区...",
     * "details": [
     * {"bookID": 1, "bookNumber": 2, "bookPrice": 99.99},
     * {"bookID": 2, "bookNumber": 1, "bookPrice": 59.99}
     * ]
     * }
     */
    @PostMapping("/createOrder")
    public BookResult createOrder(@RequestBody OrderDTO orderDTO) { // 参数类型改为OrderDTO
        try {
            // 1. 转换时间字符串为 LocalDateTime
            LocalDateTime orderTime;
            try {
                orderTime = LocalDateTime.parse(orderDTO.getOrderTime());
            } catch (DateTimeParseException e) {
                return BookResult.fail("时间格式错误，请使用 ISO 格式（如：2025-08-13T16:30:00）");
            }

            // 2. 从DTO转换为业务对象
            UserOrder order = new UserOrder();
            order.setUserID(orderDTO.getUserID());
            order.setOrderTime(orderTime);
            order.setTotalPrice(orderDTO.getTotalPrice());
            order.setOrderStatus(orderDTO.getOrderStatus());
            order.setOrderAddress(orderDTO.getOrderAddress());
            order.setUserPhone(orderDTO.getUserPhone());

            // 3. 获取详情列表（创建订单时必填）
            ArrayList<OrderDetail> details = orderDTO.getDetails();
            if (details == null || details.isEmpty()) {
                return BookResult.fail("订单详情不能为空");
            }

            // 4. 调用Service创建订单
            long orderID = orderService.createOrder(order, details);
            return BookResult.success(orderID);

        } catch (IllegalArgumentException e) {
            return BookResult.fail(e.getMessage());
        } catch (Exception e) {
            return BookResult.fail("创建订单失败：" + e.getMessage());
        }
    }


    /**
     * 5. 删除订单（含详情）
     * 前端调用示例：DELETE http://localhost:8080/order/deleteOrder/1000001
     */
    @DeleteMapping("/deleteOrder/{orderID}")
    public BookResult deleteOrder(@PathVariable long orderID) {
        try {
            int rows = orderService.deleteOrder(orderID);
            if (rows == 0) {
                return BookResult.fail("订单不存在或已删除");
            }
            return BookResult.success("删除成功，共删除" + rows + "条记录");
        } catch (Exception e) {
            return BookResult.fail("删除订单失败：" + e.getMessage());
        }
    }

    /**
     * 6. 修改订单状态
     * 前端调用示例：POST http://localhost:8080/order/updateOrderStatus
     * 请求体示例：
     * {
     * "orderID": 1000001,
     * "orderStatus": {"desc": "待发货"}
     * }
     */
    @PutMapping("/updateOrderStatus")
    public BookResult updateOrderStatus(@RequestBody OrderDTO orderDTO) { // 复用OrderDTO
        try {
            // 1. 校验必要参数（仅使用orderID和orderStatus）
            if (orderDTO.getOrderID() <= 0) {
                return BookResult.fail("订单ID不能为空或无效");
            }
            if (orderDTO.getOrderStatus() == null) {
                return BookResult.fail("订单状态不能为空");
            }
            // 校验状态合法性
            String statusDesc = orderDTO.getOrderStatus().getDesc();
            if (statusDesc == null || OrderStatus.fromDesc(statusDesc) == null) {
                return BookResult.fail("无效的订单状态：" + statusDesc);
            }

            // 2. 调用服务层修改状态
            int rows = orderService.updateOrderStatus(orderDTO.getOrderID(), orderDTO.getOrderStatus());

            // 3. 返回结果
            if (rows > 0) {
                // 使用Map包装消息和订单ID，符合BookResult的方法签名
                Map<String, Object> result = new HashMap<>();
                result.put("message", "订单状态更新成功");
                result.put("orderID", orderDTO.getOrderID());
                return BookResult.success(result);
            } else {
                return BookResult.fail("订单不存在或状态未变更（订单ID：" + orderDTO.getOrderID() + "）");
            }

        } catch (Exception e) {
            return BookResult.fail("更新订单状态失败：" + e.getMessage());
        }
    }


    /**
     * 内部静态类：通用订单DTO（适配创建订单和修改订单状态）
     * 字段说明：
     * - 创建订单时需传递：userID、orderTime、totalPrice、orderStatus、orderAddress、details
     * - 修改订单状态时需传递：orderID、orderStatus
     * - 其他字段可忽略（不影响功能）
     */
    public static class OrderDTO {
        private long orderID; // 用于修改订单状态（创建订单时无需传递）
        private int userID; // 创建订单时必填
        private String orderTime; // 创建订单时必填（时间字符串）
        private BigDecimal totalPrice; // 创建订单时必填
        private OrderStatus orderStatus; // 通用：创建时传递初始状态，修改时传递目标状态
        private String orderAddress; // 创建订单时必填
        private String userPhone;
        private ArrayList<OrderDetail> details; // 创建订单时必填（商品详情）

        // Getter和Setter（所有字段均需提供，确保JSON正常解析）
        public long getOrderID() {
            return orderID;
        }

        public void setOrderID(long orderID) {
            this.orderID = orderID;
        }

        public int getUserID() {
            return userID;
        }

        public void setUserID(int userID) {
            this.userID = userID;
        }

        public String getOrderTime() {
            return orderTime;
        }

        public void setOrderTime(String orderTime) {
            this.orderTime = orderTime;
        }

        public BigDecimal getTotalPrice() {
            return totalPrice;
        }

        public void setTotalPrice(BigDecimal totalPrice) {
            this.totalPrice = totalPrice;
        }

        public OrderStatus getOrderStatus() {
            return orderStatus;
        }

        public void setOrderStatus(OrderStatus orderStatus) {
            this.orderStatus = orderStatus;
        }

        public String getOrderAddress() {
            return orderAddress;
        }

        public void setOrderAddress(String orderAddress) {
            this.orderAddress = orderAddress;
        }

        public String getUserPhone() {
            return userPhone;
        }

        public void setUserPhone(String userPhone) {
            this.userPhone = userPhone;
        }

        public ArrayList<OrderDetail> getDetails() {
            return details;
        }

        public void setDetails(ArrayList<OrderDetail> details) {
            this.details = details;
        }
    }
}