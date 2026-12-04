package com.luxeperfume.domain.discount;
import com.luxeperfume.domain.common.Money;
import java.math.BigDecimal;

/** [POL] percent of subtotal, capped (existing rule: max ৳1,000). */
public class PercentageDiscount implements DiscountStrategy {
    private final BigDecimal percent; private final Money cap;
    public PercentageDiscount(BigDecimal percent, Money cap) {
        if (percent.signum() <= 0 || percent.compareTo(BigDecimal.valueOf(100)) > 0)
            throw new IllegalArgumentException("percent must be in (0,100]");
        this.percent = percent; this.cap = cap;
    }
    @Override public DiscountResult calculate(DiscountContext c) {
        return new DiscountResult(c.subtotal().percent(percent).min(cap).min(c.subtotal()));
    }
}
