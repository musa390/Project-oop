package com.luxeperfume.domain.payment;

/** [POL] Demo-only bKash. No merchant API, no real money. */
public class BkashDemoPayment extends BasePaymentMethod {
    @Override public String code() { return "bkash"; }
    @Override protected PaymentResult doProcess(PaymentRequest r) {
        return new PaymentResult(code(), PaymentStatus.DEMO_CONFIRMED, reference(r), r.amount(), true,
                "DEMO PAYMENT (bKash) - no real money was charged");
    }
}
