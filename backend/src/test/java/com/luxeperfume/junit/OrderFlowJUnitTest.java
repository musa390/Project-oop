package com.luxeperfume.junit;

import static org.junit.jupiter.api.Assertions.*;

import com.luxeperfume.domain.checkout.CheckoutCalculator;
import com.luxeperfume.domain.checkout.CheckoutLine;
import com.luxeperfume.domain.common.Money;
import com.luxeperfume.domain.coupon.*;
import com.luxeperfume.domain.inventory.*;
import com.luxeperfume.domain.order.OrderStatus;
import com.luxeperfume.domain.payment.*;
import com.luxeperfume.domain.shipping.ShippingPolicy;
import java.time.Instant;
import java.util.List;
import org.junit.jupiter.api.Test;

/** JUnit 5 mirror of the key checks in DomainSelfTest/ApplicationSelfTest. NOT RUN here (no Maven offline): run `mvn test` locally. */
class OrderFlowJUnitTest {
    @Test void bkashIsDemoOnly() {
        PaymentResult r = new BkashDemoPayment().process(new PaymentRequest("LUXE-1", Money.of(100)));
        assertEquals(PaymentStatus.DEMO_CONFIRMED, r.status());
        assertFalse(r.realMoneyCharged());
        assertTrue(r.receiptLabel().contains("DEMO PAYMENT"));
    }
    @Test void codStaysPending() { assertEquals(PaymentStatus.COD_PENDING, new CashOnDeliveryPayment().process(new PaymentRequest("LUXE-2", Money.of(100))).status()); }
    @Test void deliveryRule() {
        ShippingPolicy p = ShippingPolicy.defaults();
        assertEquals(Money.of(120), p.calculate(Money.of("7999.99")).charge());
        assertEquals(Money.ZERO, p.calculate(Money.of(8000)).charge());
    }
    @Test void couponCapped() {
        CheckoutCalculator c = new CheckoutCalculator(ShippingPolicy.defaults());
        var t = c.calculate(List.of(new CheckoutLine(1, Money.of(50000), 1)), CouponDefaults.luxe10(), 0, Instant.now());
        assertEquals(Money.of(1000), t.discount());
    }
    @Test void stockNeverNegative() {
        Inventory i = new Inventory(1, 1, 1);
        i.reserve(1, "O", "t");
        assertThrows(InsufficientStockException.class, () -> i.reserve(1, "O2", "t"));
    }
    @Test void illegalTransitionBlocked() { assertThrows(IllegalStateException.class, () -> OrderStatus.PENDING.transitionTo(OrderStatus.DELIVERED)); }
}
