package com.luxeperfume.domain;

import com.luxeperfume.domain.checkout.*;
import com.luxeperfume.domain.common.Money;
import com.luxeperfume.domain.coupon.*;
import com.luxeperfume.domain.discount.*;
import com.luxeperfume.domain.inventory.*;
import com.luxeperfume.domain.notification.*;
import com.luxeperfume.domain.order.OrderStatus;
import com.luxeperfume.domain.payment.*;
import com.luxeperfume.domain.shipping.*;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;

/** Dependency-free runner (no Maven/JUnit available offline). Port each check() to a JUnit 5 @Test. */
public class DomainSelfTest {
    static int pass, fail;
    static void check(String name, boolean ok) { if (ok) pass++; else { fail++; System.out.println("FAIL: " + name); } }
    static void throwsA(String name, Class<? extends Throwable> t, Runnable r) {
        try { r.run(); check(name, false); } catch (Throwable e) { check(name, t.isInstance(e)); }
    }

    public static void main(String[] a) throws Exception {
        // Money
        check("money add", Money.of("10.10").add(Money.of("0.20")).equals(Money.of("10.30")));
        // Variant pricing
        Money base = Money.of(10000);
        check("30ml=58%", PriceCalculator.variantPrice(base, VariantSize.ML30).equals(Money.of(5800)));
        check("50ml=78%", PriceCalculator.variantPrice(base, VariantSize.ML50).equals(Money.of(7800)));
        check("100ml=100%", PriceCalculator.variantPrice(base, VariantSize.ML100).equals(Money.of(10000)));
        // Discount polymorphism
        DiscountStrategy p = new PercentageDiscount(BigDecimal.TEN, Money.of(1000));
        DiscountStrategy f = new FixedAmountDiscount(Money.of(500));
        check("10% of 5000", p.calculate(new DiscountContext(Money.of(5000))).amount().equals(Money.of(500)));
        check("10% capped 1000", p.calculate(new DiscountContext(Money.of(50000))).amount().equals(Money.of(1000)));
        check("fixed<=subtotal", f.calculate(new DiscountContext(Money.of(300))).amount().equals(Money.of(300)));
        // Shipping
        ShippingPolicy sp = ShippingPolicy.defaults();
        check("ship 7999.99 = 120", sp.calculate(Money.of("7999.99")).charge().equals(Money.of(120)));
        check("ship 8000 = free", sp.calculate(Money.of(8000)).charge().equals(Money.ZERO));
        // Payment polymorphism
        PaymentMethodRegistry reg = new PaymentMethodRegistry(List.of(new BkashDemoPayment(), new NagadDemoPayment(), new CashOnDeliveryPayment()));
        PaymentRequest pr = new PaymentRequest("LUXE-1001", Money.of(5000));
        PaymentResult rb = reg.get("bkash").process(pr), rn = reg.get("nagad").process(pr), rc = reg.get("cod").process(pr);
        check("bkash demo status", rb.status() == PaymentStatus.DEMO_CONFIRMED && rb.demo());
        check("nagad demo status", rn.status() == PaymentStatus.DEMO_CONFIRMED && rn.demo());
        check("cod pending", rc.status() == PaymentStatus.COD_PENDING && !rc.demo());
        check("receipt says demo", rb.receiptLabel().contains("DEMO PAYMENT") && rn.receiptLabel().contains("DEMO PAYMENT"));
        check("never real money", !rb.realMoneyCharged() && !rn.realMoneyCharged() && !rc.realMoneyCharged());
        check("idempotent reference", reg.get("bkash").process(pr).reference().equals(rb.reference()));
        throwsA("unknown method", IllegalArgumentException.class, () -> reg.get("paypal"));
        throwsA("zero amount", IllegalArgumentException.class, () -> new PaymentRequest("X", Money.ZERO));
        // Coupon
        Coupon l10 = CouponDefaults.luxe10(); Instant now = Instant.now();
        check("LUXE10 5000->500", l10.evaluate(Money.of(5000), now, 0).amount().equals(Money.of(500)));
        check("WELCOME5 5000->250", CouponDefaults.welcome5().evaluate(Money.of(5000), now, 0).amount().equals(Money.of(250)));
        check("LUXE10 cap", l10.evaluate(Money.of(99999), now, 0).amount().equals(Money.of(1000)));
        Coupon expired = new Coupon("OLD", p, Money.ZERO, now.minusSeconds(5), null, 5);
        try { expired.evaluate(Money.of(100), now, 0); check("expired", false); } catch (CouponException e) { check("expired", e.reason() == CouponRejection.EXPIRED); }
        Coupon min = new Coupon("MIN", p, Money.of(2000), null, null, 5);
        try { min.evaluate(Money.of(100), now, 0); check("min order", false); } catch (CouponException e) { check("min order", e.reason() == CouponRejection.MIN_ORDER_NOT_MET); }
        Coupon once = new Coupon("ONCE", p, Money.ZERO, null, 1, 5); once.redeem();
        throwsA("usage limit", CouponException.class, once::redeem);
        Coupon perCust = new Coupon("PC", p, Money.ZERO, null, null, 1);
        throwsA("per-customer limit", CouponException.class, () -> perCust.evaluate(Money.of(100), now, 1));
        // Order state machine
        check("PENDING->CONFIRMED", OrderStatus.PENDING.canTransitionTo(OrderStatus.CONFIRMED));
        check("PENDING->DELIVERED blocked", !OrderStatus.PENDING.canTransitionTo(OrderStatus.DELIVERED));
        check("SHIPPED->CANCELLED blocked", !OrderStatus.SHIPPED.canTransitionTo(OrderStatus.CANCELLED));
        check("DELIVERED terminal", !OrderStatus.DELIVERED.canTransitionTo(OrderStatus.CANCELLED));
        throwsA("illegal transition throws", IllegalStateException.class, () -> OrderStatus.CANCELLED.transitionTo(OrderStatus.PENDING));
        // Inventory encapsulation
        Inventory inv = new Inventory(1, 5, 2);
        inv.reserve(3, "O1", "sys");
        check("reserve moves stock", inv.available() == 2 && inv.reserved() == 3);
        check("low stock", inv.isLowStock());
        throwsA("over-reserve", InsufficientStockException.class, () -> inv.reserve(3, "O2", "sys"));
        throwsA("negative qty", IllegalArgumentException.class, () -> inv.reserve(-1, "O2", "sys"));
        inv.release(3, "O1", "sys");
        check("cancel restores stock", inv.available() == 5 && inv.reserved() == 0);
        inv.reserve(2, "O3", "sys"); inv.commitSale(2, "O3", "sys");
        check("commit sale", inv.sold() == 2 && inv.reserved() == 0 && inv.available() == 3);
        inv.restockSold(2, "O3", "sys");
        check("restock sold", inv.sold() == 0 && inv.available() == 5);
        throwsA("adjust negative", IllegalArgumentException.class, () -> inv.adjust(-99, "x", "admin"));
        StockMovement last = inv.history().get(inv.history().size() - 1);
        check("history records", last.previousQty() == 3 && last.newQty() == 5 && "O3".equals(last.orderRef()));
        // Concurrency: 10 in stock, 50 buyers -> exactly 10 succeed, never negative
        Inventory hot = new Inventory(2, 10, 1);
        ExecutorService ex = Executors.newFixedThreadPool(16);
        AtomicInteger ok = new AtomicInteger(), no = new AtomicInteger();
        CountDownLatch go = new CountDownLatch(1);
        List<Future<?>> fs = new ArrayList<>();
        for (int i = 0; i < 50; i++) { final int n = i; fs.add(ex.submit(() -> {
            try { go.await(); hot.reserve(1, "C" + n, "u"); ok.incrementAndGet(); }
            catch (InsufficientStockException e) { no.incrementAndGet(); } catch (InterruptedException e) {} })); }
        go.countDown(); for (Future<?> x : fs) x.get(); ex.shutdown();
        check("concurrency: exactly 10 win", ok.get() == 10 && no.get() == 40);
        check("concurrency: stock never negative", hot.available() == 0 && hot.reserved() == 10);
        // Coupon concurrent redemption: limit 3, 20 attempts
        Coupon lim = new Coupon("LIM", p, Money.ZERO, null, 3, 99);
        ExecutorService ex2 = Executors.newFixedThreadPool(8); AtomicInteger redeemed = new AtomicInteger();
        List<Future<?>> f2 = new ArrayList<>();
        for (int i = 0; i < 20; i++) f2.add(ex2.submit(() -> { try { lim.redeem(); redeemed.incrementAndGet(); } catch (CouponException e) {} }));
        for (Future<?> x : f2) x.get(); ex2.shutdown();
        check("coupon concurrent limit", redeemed.get() == 3 && lim.usedCount() == 3);
        // Checkout end-to-end (server prices)
        CheckoutCalculator cc = new CheckoutCalculator(ShippingPolicy.defaults());
        CheckoutTotals t1 = cc.calculate(List.of(new CheckoutLine(1, Money.of(5800), 1)), CouponDefaults.luxe10(), 0, now);
        check("checkout 5800 LUXE10: 5800-580+120=5340", t1.total().equals(Money.of(5340)) && t1.discount().equals(Money.of(580)) && t1.shipping().equals(Money.of(120)));
        CheckoutTotals t2 = cc.calculate(List.of(new CheckoutLine(1, Money.of(10000), 1)), null, 0, now);
        check("checkout 10000 free ship", t2.total().equals(Money.of(10000)) && t2.shipping().equals(Money.ZERO));
        throwsA("empty cart", IllegalArgumentException.class, () -> cc.calculate(List.of(), null, 0, now));
        // Notification
        LogNotification log = new LogNotification();
        new EmailNotification(null, log).send(new NotificationMessage(NotificationEvent.ORDER_CREATED, "a@b.c", "s", "b"));
        check("email falls back to log without transport", log.sent().size() == 1);
        new NoOpNotification().send(new NotificationMessage(NotificationEvent.ORDER_CANCELLED, "a@b.c", "s", "b"));
        EmailTransport boom = m -> { throw new RuntimeException("provider down"); };
        new EmailNotification(boom, log).send(new NotificationMessage(NotificationEvent.ORDER_SHIPPED, "a@b.c", "s", "b"));
        check("provider failure does not break workflow", log.sent().size() == 2);

        System.out.println("PASSED=" + pass + " FAILED=" + fail);
        System.exit(fail == 0 ? 0 : 1);
    }
}
