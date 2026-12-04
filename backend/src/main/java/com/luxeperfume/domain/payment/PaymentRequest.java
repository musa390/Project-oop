package com.luxeperfume.domain.payment;
import com.luxeperfume.domain.common.Money;
public record PaymentRequest(String orderNumber, Money amount) {
    public PaymentRequest {
        if (orderNumber == null || orderNumber.isBlank()) throw new IllegalArgumentException("orderNumber required");
        if (amount == null || amount.compareTo(Money.ZERO) <= 0) throw new IllegalArgumentException("amount must be positive");
    }
}
