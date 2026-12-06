package com.luxeperfume.application.checkout;

import com.luxeperfume.application.common.*;
import com.luxeperfume.application.port.*;
import com.luxeperfume.application.settings.StoreSettings;
import com.luxeperfume.domain.cart.*;
import com.luxeperfume.domain.checkout.*;
import com.luxeperfume.domain.coupon.Coupon;
import com.luxeperfume.domain.inventory.Inventory;
import com.luxeperfume.domain.common.Money;
import com.luxeperfume.domain.shipping.ShippingPolicy;
import java.time.Clock;
import java.util.*;
import java.util.function.Supplier;

/** Re-prices everything on the server. Nothing from the browser (price, subtotal, total) is trusted. */
public class CheckoutService {
    private final CartRepository carts; private final CatalogPort catalog; private final InventoryRepository inventory;
    private final CouponRepository coupons; private final CheckoutCalculator calculator; private final Clock clock;
    private final Supplier<StoreSettings> settings;
    public CheckoutService(CartRepository c, CatalogPort cat, InventoryRepository i, CouponRepository cp, CheckoutCalculator calc, Clock clock) {
        this(c, cat, i, cp, calc, clock, StoreSettings::defaults);
    }
    public CheckoutService(CartRepository c, CatalogPort cat, InventoryRepository i, CouponRepository cp,
                           CheckoutCalculator calc, Clock clock, Supplier<StoreSettings> settings) {
        carts = c; catalog = cat; inventory = i; coupons = cp; calculator = calc; this.clock = clock;
        this.settings = settings;
    }

    public PricedCart price(long customerId, String couponCode) {
        List<CartItem> items = carts.findOrCreate(customerId).items();
        if (items.isEmpty()) throw new BusinessException(ErrorCode.CART_EMPTY, "Cart is empty");
        List<CheckoutLine> lines = new ArrayList<>(); List<VariantInfo> variants = new ArrayList<>();
        for (CartItem it : items) {
            VariantInfo v = catalog.findVariant(it.variantId()).orElseThrow(() -> new BusinessException(ErrorCode.VARIANT_NOT_FOUND, "Variant " + it.variantId() + " not found"));
            if (!v.productActive() || !v.variantActive()) throw new BusinessException(ErrorCode.VARIANT_INACTIVE, v.productName() + " is no longer available");
            int avail = inventory.find(it.variantId()).map(Inventory::available).orElse(0);
            if (avail < it.quantity()) throw new BusinessException(ErrorCode.INSUFFICIENT_STOCK, "Insufficient stock for " + v.productName());
            lines.add(new CheckoutLine(v.variantId(), v.price(), it.quantity())); variants.add(v);
        }
        Coupon coupon = null; int uses = 0;
        if (couponCode != null && !couponCode.isBlank()) {
            coupon = coupons.findByCode(couponCode.trim().toUpperCase()).orElseThrow(() -> new BusinessException(ErrorCode.COUPON_UNKNOWN, "Unknown coupon"));
            uses = coupons.customerUses(coupon.code(), customerId);
        }
        StoreSettings current = settings.get();
        ShippingPolicy shipping = new ShippingPolicy(Money.of(current.freeShippingThreshold().toPlainString()),
                Money.of(current.shippingFee().toPlainString()));
        return new PricedCart(lines, variants,
                calculator.calculate(lines, coupon, uses, clock.instant(), shipping, current.taxRate()), coupon);
    }
}
