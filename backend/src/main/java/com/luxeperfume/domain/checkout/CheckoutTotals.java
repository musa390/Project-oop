package com.luxeperfume.domain.checkout;
import com.luxeperfume.domain.common.Money;
public record CheckoutTotals(Money subtotal, Money discount, Money shipping, Money tax, Money total) {
    public CheckoutTotals(Money subtotal, Money discount, Money shipping, Money total) {
        this(subtotal, discount, shipping, Money.ZERO, total);
    }
}
