package com.luxeperfume.application.checkout;
import com.luxeperfume.application.port.VariantInfo;
import com.luxeperfume.domain.checkout.*;
import com.luxeperfume.domain.coupon.Coupon;
import java.util.List;
public record PricedCart(List<CheckoutLine> lines, List<VariantInfo> variants, CheckoutTotals totals, Coupon coupon) {}
