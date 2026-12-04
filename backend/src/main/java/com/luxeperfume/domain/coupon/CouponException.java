package com.luxeperfume.domain.coupon;
public class CouponException extends RuntimeException {
    private final CouponRejection reason;
    public CouponException(CouponRejection reason) { super("Coupon rejected: " + reason); this.reason = reason; }
    public CouponRejection reason() { return reason; }
}
