package com.luxeperfume.domain.payment;

/** [POL] COD: never shown as collected before delivery. */
public class CashOnDeliveryPayment extends BasePaymentMethod {
    @Override public String code() { return "cod"; }
    @Override protected PaymentResult doProcess(PaymentRequest r) {
        return new PaymentResult(code(), PaymentStatus.COD_PENDING, "COD-" + r.orderNumber(), r.amount(), false,
                "Cash on Delivery - payable when the order is delivered");
    }
}
