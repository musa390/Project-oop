package com.luxeperfume.domain.payment;
import com.luxeperfume.domain.common.Money;
import com.fasterxml.jackson.annotation.JsonAutoDetect;
import java.time.Instant;
/** [ENC] Stored payment row. Status only changes via cancel(). Always demo/COD: no real gateway. */
@JsonAutoDetect(fieldVisibility=JsonAutoDetect.Visibility.ANY,getterVisibility=JsonAutoDetect.Visibility.NONE,isGetterVisibility=JsonAutoDetect.Visibility.NONE)
public class PaymentRecord {
    private final String paymentId, orderNumber, methodCode, reference, receiptLabel;
    private final Money amount; private final boolean demo; private final Instant createdAt;
    private PaymentStatus status;
    public PaymentRecord(String paymentId, String orderNumber, PaymentResult r, Instant createdAt) {
        this.paymentId = paymentId; this.orderNumber = orderNumber; this.methodCode = r.methodCode();
        this.reference = r.reference(); this.receiptLabel = r.receiptLabel(); this.amount = r.amount();
        this.demo = r.demo(); this.status = r.status(); this.createdAt = createdAt;
    }
    public synchronized void cancel() { status = PaymentStatus.CANCELLED; }
    public String paymentId() { return paymentId; }
    public String orderNumber() { return orderNumber; }
    public String methodCode() { return methodCode; }
    public String reference() { return reference; }
    public String receiptLabel() { return receiptLabel; }
    public Money amount() { return amount; }
    public boolean demo() { return demo; }
    public Instant createdAt() { return createdAt; }
    public synchronized PaymentStatus status() { return status; }
}
