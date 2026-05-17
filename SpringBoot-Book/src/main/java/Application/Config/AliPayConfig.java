package Application.Config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;


@Component
@ConfigurationProperties(prefix = "alipay")
public class AliPayConfig {
    //拿到所有配置信息
    //APPID
    private String appId;
    //应用私钥
    private String appPrivateKey;
    //支付宝公钥
    private String alipayPublicKey;
    //公网地址
    private String notifyUrl;

    public AliPayConfig() {
    }

    public AliPayConfig(String appId, String appPrivateKey, String alipayPublicKey, String notifyUrl) {
        this.appId = appId;
        this.appPrivateKey = appPrivateKey;
        this.alipayPublicKey = alipayPublicKey;
        this.notifyUrl = notifyUrl;
    }

    /**
     * 获取
     *
     * @return appId
     */
    public String getAppId() {
        return appId;
    }

    /**
     * 设置
     *
     * @param appId
     */
    public void setAppId(String appId) {
        this.appId = appId;
    }

    /**
     * 获取
     *
     * @return appPrivateKey
     */
    public String getAppPrivateKey() {
        return appPrivateKey;
    }

    /**
     * 设置
     *
     * @param appPrivateKey
     */
    public void setAppPrivateKey(String appPrivateKey) {
        this.appPrivateKey = appPrivateKey;
    }

    /**
     * 获取
     *
     * @return alipayPublicKey
     */
    public String getAlipayPublicKey() {
        return alipayPublicKey;
    }

    /**
     * 设置
     *
     * @param alipayPublicKey
     */
    public void setAlipayPublicKey(String alipayPublicKey) {
        this.alipayPublicKey = alipayPublicKey;
    }

    /**
     * 获取
     *
     * @return notifyUrl
     */
    public String getNotifyUrl() {
        return notifyUrl;
    }

    /**
     * 设置
     *
     * @param notifyUrl
     */
    public void setNotifyUrl(String notifyUrl) {
        this.notifyUrl = notifyUrl;
    }

    public String toString() {
        return "AlipayConfig{appId = " + appId + ", appPrivateKey = " + appPrivateKey + ", alipayPublicKey = " + alipayPublicKey + ", notifyUrl = " + notifyUrl + "}";
    }
}
