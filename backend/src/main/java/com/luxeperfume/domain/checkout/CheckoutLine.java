package com.luxeperfume.domain.checkout;
import com.luxeperfume.domain.common.Money;
/** unitPrice MUST come from the database, never from the browser. */
public record CheckoutLine(long variantId, Money unitPrice, int quantity) {
    public CheckoutLine { if (quantity <= 0) throw new IllegalArgumentException("quantity must be positive"); }
    public Money lineTotal() { return unitPrice.times(quantity); }
}
