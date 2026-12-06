import java.math.BigDecimal;

public class Order {
    // 字段（对应 C 的 struct 成员）
    private String orderId;
    // TODO: 照着上面这行，自己敲出 userId、amount(类型是 BigDecimal)、status 三个字段
    private String userId;
    private BigDecimal amount;
    private String status;
    // TODO: 4个字段敲完后，把光标停在这里，按 Alt + Insert：

    public Order(String orderId, String userId, BigDecimal amount, String status) {
        this.orderId = orderId;
        this.userId = userId;
        this.amount = amount;
        this.status = status;
    }

    public String getOrderId() {
        return orderId;
    }

    public void setOrderId(String orderId) {
        this.orderId = orderId;
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    @Override
    public String toString() {
        return "Order{" +
                "orderId='" + orderId + '\'' +
                ", userId='" + userId + '\'' +
                ", amount=" + amount +
                ", status='" + status + '\'' +
                '}';
    }
}