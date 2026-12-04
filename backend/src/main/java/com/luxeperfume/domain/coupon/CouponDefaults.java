package com.luxeperfume.domain.coupon;

import com.luxeperfume.domain.common.Money;
import com.luxeperfume.domain.discount.PercentageDiscount;
import java.math.BigDecimal;

/** Existing demo coupons from the customer site: LUXE10 = 10%, WELCOME5 = 5%, max discount ৳1,000. */
public final class CouponDefaults {
    private CouponDefaults() {}
    private static final Money CAP = Money.of(1000);
    public static Coupon luxe10() { return new Coupon("LUXE10", new PercentageDiscount(BigDecimal.TEN, CAP), Money.ZERO, null, null, Integer.MAX_VALUE); }
    public static Coupon welcome5() { return new Coupon("WELCOME5", new PercentageDiscount(BigDecimal.valueOf(5), CAP), Money.ZERO, null, null, Integer.MAX_VALUE); }
}
