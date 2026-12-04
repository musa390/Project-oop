package com.luxeperfume.domain.payment;
/** [ABS] Contract every payment method fulfils. */
public interface PaymentMethod {
    String code();
    PaymentResult process(PaymentRequest request);
}
