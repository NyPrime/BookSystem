package Application.Controller;

import Application.Config.AliPayConfig;
import Application.Pojo.OrderStatus;
import Application.Pojo.UserOrder;
import Application.Service.OrderService;
import com.alibaba.fastjson.JSONObject;
import com.alipay.api.AlipayApiException;
import com.alipay.api.AlipayClient;
import com.alipay.api.DefaultAlipayClient;
import com.alipay.api.internal.util.AlipaySignature;
import com.alipay.api.request.AlipayTradePagePayRequest;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/alipay")
@CrossOrigin(origins = "http://localhost:5173") // 允许前端跨域请求
public class AliPayController {
    //支付宝沙箱网关
    private static final String GATEWAY_URL = "https://openapi-sandbox.dl.alipaydev.com/gateway.do";
    //返回数据格式
    private static final String FORMAT = "JSON";
    //字符编码
    private static final String CHARSET = "UTF-8";
    //签名方式
    private static final String SIGN_TYPE = "RSA2";

    @Resource
    private AliPayConfig aliPayConfig;

    @Resource
    private OrderService orderService;

    @GetMapping("/pay") // &subject=xxx&traceNo=xxx&totalAmount=xxx
    public void pay(long orderID, HttpServletResponse httpResponse) throws Exception {

        // 1. 获取订单信息
        UserOrder userOrder = orderService.getOrderByOrderID(orderID);

        AlipayClient alipayClient = new DefaultAlipayClient(GATEWAY_URL, aliPayConfig.getAppId(),
                aliPayConfig.getAppPrivateKey(), FORMAT, CHARSET, aliPayConfig.getAlipayPublicKey(), SIGN_TYPE);

        // 2. 创建 Request并设置Request参数
        AlipayTradePagePayRequest request = new AlipayTradePagePayRequest();  // 发送请求的 Request类
        request.setNotifyUrl(aliPayConfig.getNotifyUrl());
        JSONObject bizContent = new JSONObject();
        bizContent.put("out_trade_no", userOrder.getOrderID());  // 我们自己生成的订单编号
        bizContent.put("total_amount", userOrder.getTotalPrice()); // 订单的总金额
        bizContent.put("subject", userOrder.getOrderID());   // 支付的名称
        bizContent.put("product_code", "FAST_INSTANT_TRADE_PAY");  // 固定配置
        request.setBizContent(bizContent.toString());
        request.setReturnUrl("http://localhost:5173/payback");

        // 执行请求，拿到响应的结果，返回给浏览器
        String form = "";
        try {
            form = alipayClient.pageExecute(request).getBody(); // 调用SDK生成表单
        } catch (AlipayApiException e) {
            e.printStackTrace();
        }
        httpResponse.setContentType("text/html;charset=" + CHARSET);
        httpResponse.getWriter().write(form);// 直接将完整的表单html输出到页面
        httpResponse.getWriter().flush();
        httpResponse.getWriter().close();
    }

    @PostMapping("/notify")
    public String payNotify(HttpServletRequest request) throws Exception {
        // 1. 仅处理“支付成功”的回调（TRADE_SUCCESS）
        String tradeStatus = request.getParameter("trade_status");
        if (!"TRADE_SUCCESS".equals(tradeStatus)) {
            return "fail"; // 非支付成功状态，支付宝会重试，直接返回失败
        }

        System.out.println("=========支付宝异步回调========");
        // 2. 提取回调参数
        Map<String, String> params = new HashMap<>();
        Map<String, String[]> requestParams = request.getParameterMap();
        for (String name : requestParams.keySet()) {
            params.put(name, request.getParameter(name));
            System.out.println(name + " = " + request.getParameter(name)); // 打印参数，便于调试
        }

        // 3. 关键参数提取
        String outTradeNo = params.get("out_trade_no"); // 商户订单号（你的 orderID）
        String gmtPayment = params.get("gmt_payment"); // 支付宝支付时间（格式：yyyy-MM-dd HH:mm:ss）
        String alipayTradeNo = params.get("trade_no"); // 支付宝交易凭证号
        String sign = params.get("sign"); // 签名

        // 4. 支付宝验签（防止伪造请求）
        String content = AlipaySignature.getSignCheckContentV1(params);
        boolean checkSignature = AlipaySignature.rsa256CheckContent(
                content, sign, aliPayConfig.getAlipayPublicKey(), CHARSET
        );
        if (!checkSignature) {
            System.out.println("支付宝验签失败：订单号=" + outTradeNo);
            return "fail";
        }

        // 5. 验签通过：更新订单支付信息
        try {
            // 5.1 转换支付时间（支付宝返回格式 → LocalDateTime）
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
            LocalDateTime payTime = LocalDateTime.parse(gmtPayment, formatter);

            // 5.2 转换订单号（字符串 → long）
            long orderID = Long.parseLong(outTradeNo);

            // 5.3 调用服务更新订单（状态设为 PAID，即“已支付”）
            int rows = orderService.updateOrderPayInfo(
                    orderID,
                    OrderStatus.PAID, // 枚举值，需确保其 desc 为“已支付”
                    payTime,
                    alipayTradeNo
            );

            if (rows > 0) {
                System.out.println("订单支付信息更新成功：orderID=" + orderID + "，支付时间=" + payTime);
                return "success"; // 必须返回“success”，否则支付宝会重复回调
            } else {
                System.out.println("订单不存在，更新失败：orderID=" + orderID);
                return "fail";
            }
        } catch (Exception e) {
            System.out.println("更新订单支付信息异常：" + e.getMessage());
            e.printStackTrace();
            return "fail";
        }
    }

}
