package com.luxeperfume.domain.checkout;

import com.luxeperfume.domain.common.Money;
import com.luxeperfume.domain.coupon.Coupon;
import com.luxeperfume.domain.shipping.ShippingPolicy;
import java.time.Instant;
import java.math.BigDecimal;
import java.util.List;

/** Server-side recalculation. Delivery is decided on the pre-discount subtotal (assumption: confirm against ZIP). */
public class CheckoutCalculator {
    private final ShippingPolicy shippingPolicy;
    public CheckoutCalculator(ShippingPolicy p) { this.shippingPolicy = p; }

    public CheckoutTotals calculate(List<CheckoutLine> lines, Coupon coupon, int customerPriorCouponUses, Instant now) {
        return calculate(lines, coupon, customerPriorCouponUses, now, shippingPolicy, BigDecimal.ZERO);
    }

    public CheckoutTotals calculate(List<CheckoutLine> lines, Coupon coupon, int customerPriorCouponUses, Instant now,
                                    ShippingPolicy currentShippingPolicy, BigDecimal taxRate) {
        if (lines.isEmpty()) throw new IllegalArgumentException("Cart is empty");
        Money subtotal = lines.stream().map(CheckoutLine::lineTotal).reduce(Money.ZERO, Money::add);
        Money discount = coupon == null ? Money.ZERO : coupon.evaluate(subtotal, now, customerPriorCouponUses).amount();
        Money shipping = currentShippingPolicy.calculate(subtotal).charge();
        Money taxable = subtotal.subtract(discount);
        Money tax = taxable.percent(taxRate);
        return new CheckoutTotals(subtotal, discount, shipping, tax, taxable.add(shipping).add(tax));
    }
}
