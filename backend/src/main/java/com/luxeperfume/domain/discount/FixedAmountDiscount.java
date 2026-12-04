package com.luxeperfume.domain.discount;
import com.luxeperfume.domain.common.Money;

/** [POL] flat amount, never more than the subtotal. */
public class FixedAmountDiscount implements DiscountStrategy {
    private final Money amount;
    public FixedAmountDiscount(Money amount) {
        if (amount.compareTo(Money.ZERO) <= 0) throw new IllegalArgumentException("amount must be positive");
        this.amount = amount;
    }
    @Override public DiscountResult calculate(DiscountContext c) {
        return new DiscountResult(amount.min(c.subtotal()));
    }
}
