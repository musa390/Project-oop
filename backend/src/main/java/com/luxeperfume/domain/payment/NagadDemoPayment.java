package com.luxeperfume.domain.payment;

/** [POL] Demo-only Nagad. No merchant API, no real money. */
public class NagadDemoPayment extends BasePaymentMethod {
    @Override public String code() { return "nagad"; }
    @Override protected PaymentResult doProcess(PaymentRequest r) {
        return new PaymentResult(code(), PaymentStatus.DEMO_CONFIRMED, reference(r), r.amount(), true,
                "DEMO PAYMENT (Nagad) - no real money was charged");
    }
}
