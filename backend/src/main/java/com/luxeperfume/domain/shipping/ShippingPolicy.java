package com.luxeperfume.domain.shipping;
import com.luxeperfume.domain.common.Money;

/** Config-driven selector. Defaults: ৳120 below ৳8,000, free at/above. Replace with zone lookup later. */
public class ShippingPolicy {
    private final Money freeThreshold; private final ShippingStrategy standard; private final ShippingStrategy free = new FreeShipping();
    public ShippingPolicy(Money freeThreshold, Money standardCharge) {
        this.freeThreshold = freeThreshold; this.standard = new StandardShipping(standardCharge);
    }
    public static ShippingPolicy defaults() { return new ShippingPolicy(Money.of(8000), Money.of(120)); }
    public ShippingResult calculate(Money subtotal) {
        ShippingStrategy s = subtotal.compareTo(freeThreshold) >= 0 ? free : standard;
        return s.calculate(new ShippingContext(subtotal));
    }
}
