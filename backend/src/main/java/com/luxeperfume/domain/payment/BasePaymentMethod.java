package com.luxeperfume.domain.payment;

/** [INH] Shared behaviour (validation, deterministic reference) inherited by all methods.
 *  [ABS] Template method: process() fixed, doProcess() supplied by subclasses. */
public abstract class BasePaymentMethod implements PaymentMethod {
    @Override public final PaymentResult process(PaymentRequest request) {
        if (request == null) throw new IllegalArgumentException("request required");
        return doProcess(request);
    }
    protected abstract PaymentResult doProcess(PaymentRequest request);
    /** Same order + method always yields same reference, so a retry cannot create a second one. */
    protected String reference(PaymentRequest r) { return "DEMO-" + code().toUpperCase() + "-" + r.orderNumber(); }
}
