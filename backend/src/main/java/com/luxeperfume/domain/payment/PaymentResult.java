package com.luxeperfume.domain.payment;
import com.luxeperfume.domain.common.Money;
/** realMoneyCharged is always false in this project: no real gateway exists. */
public record PaymentResult(String methodCode, PaymentStatus status, String reference,
                            Money amount, boolean demo, String receiptLabel) {
    public boolean realMoneyCharged() { return false; }
}
