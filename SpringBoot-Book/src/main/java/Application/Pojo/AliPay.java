package Application.Pojo;

public class AliPay {
    private String traceNo;
    private double totalAmount;
    private String subject;
    private String alipayTraceNo;

    public AliPay() {
    }

    public AliPay(String traceNo, double totalAmount, String subject, String alipayTraceNo) {
        this.traceNo = traceNo;
        this.totalAmount = totalAmount;
        this.subject = subject;
        this.alipayTraceNo = alipayTraceNo;
    }

    /**
     * 获取
     * @return traceNo
     */
    public String getTraceNo() {
        return traceNo;
    }

    /**
     * 设置
     * @param traceNo
     */
    public void setTraceNo(String traceNo) {
        this.traceNo = traceNo;
    }

    /**
     * 获取
     * @return totalAmount
     */
    public double getTotalAmount() {
        return totalAmount;
    }

    /**
     * 设置
     * @param totalAmount
     */
    public void setTotalAmount(double totalAmount) {
        this.totalAmount = totalAmount;
    }

    /**
     * 获取
     * @return subject
     */
    public String getSubject() {
        return subject;
    }

    /**
     * 设置
     * @param subject
     */
    public void setSubject(String subject) {
        this.subject = subject;
    }

    /**
     * 获取
     * @return alipayTraceNo
     */
    public String getAlipayTraceNo() {
        return alipayTraceNo;
    }

    /**
     * 设置
     * @param alipayTraceNo
     */
    public void setAlipayTraceNo(String alipayTraceNo) {
        this.alipayTraceNo = alipayTraceNo;
    }

    public String toString() {
        return "AliPay{traceNo = " + traceNo + ", totalAmount = " + totalAmount + ", subject = " + subject + ", alipayTraceNo = " + alipayTraceNo + "}";
    }
}
