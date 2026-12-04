package com.luxeperfume.domain.common;

import com.fasterxml.jackson.annotation.JsonValue;
import java.math.BigDecimal;
import java.math.RoundingMode;

/** [ENC] Immutable BDT money value. BigDecimal only; never double. */
public final class Money implements Comparable<Money> {
    public static final Money ZERO = new Money(BigDecimal.ZERO);
    private final BigDecimal amount;

    private Money(BigDecimal a) { this.amount = a.setScale(2, RoundingMode.HALF_UP); }

    public static Money of(long taka) { return new Money(BigDecimal.valueOf(taka)); }
    public static Money of(String v) { return new Money(new BigDecimal(v)); }

    @JsonValue public BigDecimal amount() { return amount; }
    public Money add(Money o) { return new Money(amount.add(o.amount)); }
    public Money subtract(Money o) { return new Money(amount.subtract(o.amount)); }
    public Money times(int qty) { return new Money(amount.multiply(BigDecimal.valueOf(qty))); }
    public Money percent(BigDecimal pct) {
        return new Money(amount.multiply(pct).divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP));
    }
    public Money min(Money o) { return compareTo(o) <= 0 ? this : o; }
    public boolean isNegative() { return amount.signum() < 0; }
    public Money roundToWholeTaka() { return new Money(amount.setScale(0, RoundingMode.HALF_UP)); }
    @Override public int compareTo(Money o) { return amount.compareTo(o.amount); }
    @Override public boolean equals(Object o) { return o instanceof Money m && amount.compareTo(m.amount) == 0; }
    @Override public int hashCode() { return amount.stripTrailingZeros().hashCode(); }
    @Override public String toString() { return "৳" + amount.toPlainString(); }
}
