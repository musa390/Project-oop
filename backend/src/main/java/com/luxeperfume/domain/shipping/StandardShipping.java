package com.luxeperfume.domain.shipping;
import com.luxeperfume.domain.common.Money;
/** [POL] */
public class StandardShipping implements ShippingStrategy {
    private final Money charge;
    public StandardShipping(Money charge) { this.charge = charge; }
    @Override public ShippingResult calculate(ShippingContext c) { return new ShippingResult(charge, "Standard delivery"); }
}
