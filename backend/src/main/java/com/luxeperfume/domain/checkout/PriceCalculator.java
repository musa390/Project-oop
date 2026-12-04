package com.luxeperfume.domain.checkout;
import com.luxeperfume.domain.common.Money;
import java.math.BigDecimal;

public final class PriceCalculator {
    private PriceCalculator() {}
    /** Whole-taka rounding, HALF_UP (assumption: confirm against ZIP). */
    public static Money variantPrice(Money basePrice, VariantSize size) {
        return basePrice.percent(BigDecimal.valueOf(size.percentOfBase())).roundToWholeTaka();
    }
}
