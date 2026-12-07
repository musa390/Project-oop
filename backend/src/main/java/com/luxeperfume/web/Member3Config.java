package com.luxeperfume.web;

import com.luxeperfume.application.cart.CartService;
import com.luxeperfume.application.checkout.CheckoutService;
import com.luxeperfume.application.inventory.InventoryService;
import com.luxeperfume.application.order.OrderService;
import com.luxeperfume.application.port.*;
import com.luxeperfume.application.wishlist.WishlistService;
import com.luxeperfume.application.settings.StoreSettingsService;
import com.luxeperfume.domain.checkout.CheckoutCalculator;
import com.luxeperfume.domain.notification.*;
import com.luxeperfume.domain.payment.*;
import com.luxeperfume.domain.shipping.ShippingPolicy;
import com.luxeperfume.domain.common.Money;
import java.time.Clock;
import java.util.List;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.*;

/** Wires the domain services to JDBC adapters backed by the Flyway MySQL schema. */
@Configuration
public class Member3Config {
    @Bean Clock clock() { return Clock.systemUTC(); }
    @Bean ShippingPolicy shippingPolicy(@Value("${luxe.shipping.free-threshold:8000}") long threshold, @Value("${luxe.shipping.standard-charge:120}") long charge) {
        return new ShippingPolicy(Money.of(threshold), Money.of(charge));
    }
    @Bean PaymentMethodRegistry paymentMethods() { return new PaymentMethodRegistry(List.of(new CashOnDeliveryPayment())); }
    /** No Resend key -> log notifier. Add an EmailTransport bean later and pass it here. */
    @Bean NotificationService notificationService() { return new EmailNotification(null, new LogNotification()); }
    @Bean CheckoutService checkoutService(CartRepository c, CatalogPort cat, InventoryRepository i, CouponRepository cp,
                                          ShippingPolicy sp, Clock clock, StoreSettingsService settings) {
        return new CheckoutService(c, cat, i, cp, new CheckoutCalculator(sp), clock, settings::current);
    }
    @Bean CartService cartService(CartRepository c, CatalogPort cat, InventoryRepository i) { return new CartService(c, cat, i); }
    @Bean WishlistService wishlistService(WishlistRepository w) { return new WishlistService(w); }
    @Bean InventoryService inventoryService(InventoryRepository i) { return new InventoryService(i); }
    @Bean OrderService orderService(CartRepository c, CheckoutService co, InventoryRepository i, CouponRepository cp, OrderRepository o,
                                    PaymentRepository p, PaymentMethodRegistry m, NotificationService n, Clock clock) {
        return new OrderService(c, co, i, cp, o, p, m, n, clock);
    }
}
