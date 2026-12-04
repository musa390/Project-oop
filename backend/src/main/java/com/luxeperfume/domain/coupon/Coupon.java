package com.luxeperfume.domain.coupon;

import com.luxeperfume.domain.common.Money;
import com.luxeperfume.domain.discount.*;
import java.time.Instant;

/** [ENC] Rules guarded inside the object. [POL] Delegates amount calculation to a DiscountStrategy. */
public class Coupon {
    private final String code;
    private final DiscountStrategy strategy;
    private final Money minOrder;
    private final Instant expiresAt;       // null = never
    private final Integer usageLimit;      // null = unlimited
    private final int perCustomerLimit;
    private boolean active = true;
    private int usedCount;

    public Coupon(String code, DiscountStrategy strategy, Money minOrder, Instant expiresAt,
                  Integer usageLimit, int perCustomerLimit) {
        this.code = code.trim().toUpperCase(); this.strategy = strategy; this.minOrder = minOrder;
        this.expiresAt = expiresAt; this.usageLimit = usageLimit; this.perCustomerLimit = perCustomerLimit;
    }

    public String code() { return code; }
    public synchronized void deactivate() { active = false; }
    public synchronized int usedCount() { return usedCount; }
    /** Restore the persisted redemption counter when hydrating from the database. */
    public synchronized void restoreUsedCount(int value) { if(value<0) throw new IllegalArgumentException("negative coupon use count"); usedCount=value; }

    /** Validates and calculates. Does NOT consume a use. */
    public synchronized DiscountResult evaluate(Money subtotal, Instant now, int customerPriorUses) {
        if (!active) throw new CouponException(CouponRejection.INACTIVE);
        if (expiresAt != null && !now.isBefore(expiresAt)) throw new CouponException(CouponRejection.EXPIRED);
        if (usageLimit != null && usedCount >= usageLimit) throw new CouponException(CouponRejection.USAGE_LIMIT_REACHED);
        if (customerPriorUses >= perCustomerLimit) throw new CouponException(CouponRejection.CUSTOMER_LIMIT_REACHED);
        if (subtotal.compareTo(minOrder) < 0) throw new CouponException(CouponRejection.MIN_ORDER_NOT_MET);
        return strategy.calculate(new DiscountContext(subtotal));
    }

    /** Call inside the order transaction, right after evaluate(). */
    public synchronized void redeem() {
        if (usageLimit != null && usedCount >= usageLimit) throw new CouponException(CouponRejection.USAGE_LIMIT_REACHED);
        usedCount++;
    }

    /** Used when an order is cancelled or order creation is rolled back. */
    public synchronized void undoRedeem() { if (usedCount > 0) usedCount--; }
}
