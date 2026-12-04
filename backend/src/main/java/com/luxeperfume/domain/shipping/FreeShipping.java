package com.luxeperfume.domain.shipping;
import com.luxeperfume.domain.common.Money;
/** [POL] */
public class FreeShipping implements ShippingStrategy {
    @Override public ShippingResult calculate(ShippingContext c) { return new ShippingResult(Money.ZERO, "Free delivery"); }
}
