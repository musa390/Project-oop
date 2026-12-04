package com.luxeperfume.domain;

import com.luxeperfume.application.cart.*;
import com.luxeperfume.application.checkout.CheckoutService;
import com.luxeperfume.application.common.*;
import com.luxeperfume.application.inventory.InventoryService;
import com.luxeperfume.application.order.*;
import com.luxeperfume.application.port.VariantInfo;
import com.luxeperfume.application.wishlist.WishlistService;
import com.luxeperfume.domain.checkout.CheckoutCalculator;
import com.luxeperfume.domain.common.Money;
import com.luxeperfume.domain.coupon.*;
import com.luxeperfume.domain.inventory.Inventory;
import com.luxeperfume.domain.notification.*;
import com.luxeperfume.domain.order.*;
import com.luxeperfume.domain.payment.*;
import com.luxeperfume.domain.shipping.ShippingPolicy;
import com.luxeperfume.infrastructure.memory.InMemoryStores.*;
import java.time.Clock;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;

public class ApplicationSelfTest {
    static int pass, fail;
    static Env e;   // static so lambdas can capture it after reassignment
    static void check(String n, boolean ok) { if (ok) pass++; else { fail++; System.out.println("FAIL: " + n); } }
    static ErrorCode codeOf(Runnable r) { try { r.run(); return null; } catch (BusinessException e) { return e.code(); } }

    /** Payment repo that fails on save -> proves rollback. */
    static class FailingPayments extends Payments { boolean fail; @Override public synchronized void save(PaymentRecord p) { if (fail) throw new IllegalStateException("db down"); super.save(p); } }

    static class Env {
        Catalog catalog = new Catalog(); Carts carts = new Carts(); Wishlists wl = new Wishlists(); Inventories inv = new Inventories();
        Coupons coupons = new Coupons(); Orders orders = new Orders(); FailingPayments pays = new FailingPayments(); LogNotification log = new LogNotification();
        CartService cart; CheckoutService checkout; OrderService svc; InventoryService invSvc; WishlistService wish;
        Env() {
            catalog.put(new VariantInfo(1, 10, "Oud Royale", "OUD-50", 50, Money.of(7800), true, true));
            catalog.put(new VariantInfo(2, 11, "Citrus Dawn", "CIT-30", 30, Money.of(2900), true, true));
            catalog.put(new VariantInfo(3, 12, "Retired", "OLD-100", 100, Money.of(9000), true, false));
            inv.put(new Inventory(1, 20, 3)); inv.put(new Inventory(2, 10, 3)); inv.put(new Inventory(3, 5, 1));
            coupons.put(CouponDefaults.luxe10()); coupons.put(CouponDefaults.welcome5());
            cart = new CartService(carts, catalog, inv);
            checkout = new CheckoutService(carts, catalog, inv, coupons, new CheckoutCalculator(ShippingPolicy.defaults()), Clock.systemUTC());
            svc = new OrderService(carts, checkout, inv, coupons, orders, pays,
                    new PaymentMethodRegistry(List.of(new BkashDemoPayment(), new NagadDemoPayment(), new CashOnDeliveryPayment())), log, Clock.systemUTC());
            invSvc = new InventoryService(inv); wish = new WishlistService(wl);
        }
        PlaceOrderCommand cmd(long cid, String coupon, String pay, String key) {
            return new PlaceOrderCommand(cid, new CustomerSnapshot("Test " + cid, "t" + cid + "@x.com", "017"), new AddressSnapshot("Test", "Road 1", "Dhaka", "017"), coupon, pay, key);
        }
    }

    public static void main(String[] a) throws Exception {
        // ---- Cart
        e = new Env();
        CartView v = e.cart.add(1, 1, 2);
        check("cart price from catalog", v.subtotal().equals(Money.of(15600)));
        e.cart.add(1, 1, 1);
        check("duplicate variant merges", e.cart.view(1).lines().size() == 1 && e.cart.view(1).lines().get(0).quantity() == 3);
        check("over-stock rejected", ErrorCode.INSUFFICIENT_STOCK == codeOf(() -> e.cart.add(1, 1, 18)));
        check("inactive variant rejected", ErrorCode.VARIANT_INACTIVE == codeOf(() -> e.cart.add(1, 3, 1)));
        check("unknown variant rejected", ErrorCode.VARIANT_NOT_FOUND == codeOf(() -> e.cart.add(1, 999, 1)));
        check("zero qty rejected", ErrorCode.VALIDATION_ERROR == codeOf(() -> e.cart.add(1, 1, 0)));
        e.cart.update(1, 1, 5); check("update qty", e.cart.view(1).lines().get(0).quantity() == 5);
        e.cart.remove(1, 1); check("remove", e.cart.view(1).lines().isEmpty());
        e.cart.add(2, 2, 1); check("carts are per-customer", e.cart.view(1).lines().isEmpty() && e.cart.view(2).lines().size() == 1);
        e.cart.clear(2); check("clear", e.cart.view(2).lines().isEmpty());
        // merge guest cart
        MergeResult mr = e.cart.merge(5, List.of(new GuestLine(2, 50), new GuestLine(999, 1), new GuestLine(1, 2)));
        check("merge caps to stock", mr.cart().lines().stream().filter(l -> l.variantId() == 2).findFirst().get().quantity() == 10 && mr.adjusted().contains(2L));
        check("merge skips unknown", mr.skipped().contains(999L));
        // ---- Wishlist
        e.wish.add(1, 10); e.wish.add(1, 10); e.wish.add(1, 11);
        check("wishlist no duplicates", e.wish.view(1).equals(List.of(10L, 11L)));
        e.wish.remove(1, 10); check("wishlist remove", e.wish.view(1).equals(List.of(11L)));
        check("wishlist reserves no stock", e.inv.find(1).get().reserved() == 0);

        // ---- Place order (bKash demo, LUXE10)
        e = new Env(); e.cart.add(1, 1, 1); e.cart.add(1, 2, 1);          // 7800 + 2900 = 10700
        Order o = e.svc.place(e.cmd(1, "luxe10", "bkash", "k1"));
        check("totals: subtotal 10700", o.subtotal().equals(Money.of(10700)));
        check("coupon 10% capped 1000 -> 1000", o.discount().equals(Money.of(1000)));
        check("free delivery >= 8000", o.shipping().equals(Money.ZERO));
        check("total 9700", o.total().equals(Money.of(9700)));
        check("demo payment -> CONFIRMED", o.status() == OrderStatus.CONFIRMED);
        PaymentRecord pr = e.pays.findByOrderNumber(o.orderNumber()).get();
        check("payment DEMO_CONFIRMED + demo", pr.status() == PaymentStatus.DEMO_CONFIRMED && pr.demo() && pr.receiptLabel().contains("DEMO PAYMENT"));
        check("stock reserved", e.inv.find(1).get().available() == 19 && e.inv.find(1).get().reserved() == 1);
        check("cart cleared after order", e.cart.view(1).lines().isEmpty());
        check("coupon redemption recorded", e.coupons.redemptionCount() == 1);
        check("notifications sent", e.log.sent().size() == 2);
        check("order snapshot items", o.items().get(0).productName().equals("Oud Royale") && o.items().get(0).sku().equals("OUD-50"));
        e.catalog.put(new VariantInfo(1, 10, "RENAMED", "X", 50, Money.of(99999), true, true));
        check("snapshot unaffected by catalog change", e.svc.get(1, o.orderNumber()).items().get(0).unitPrice().equals(Money.of(7800)) && e.svc.get(1, o.orderNumber()).total().equals(Money.of(9700)));
        e.catalog.put(new VariantInfo(1, 10, "Oud Royale", "OUD-50", 50, Money.of(7800), true, true));
        // idempotent retry
        e.cart.add(1, 1, 1);
        Order retry = e.svc.place(e.cmd(1, "luxe10", "bkash", "k1"));
        check("retry returns same order", retry.orderNumber().equals(o.orderNumber()) && e.orders.findAll().size() == 1);
        check("retry does not reserve again", e.inv.find(1).get().reserved() == 1);
        // ownership
        check("other customer cannot read order", ErrorCode.ORDER_NOT_FOUND == codeOf(() -> e.svc.get(2, o.orderNumber())));
        check("other customer cannot cancel", ErrorCode.ORDER_NOT_FOUND == codeOf(() -> e.svc.cancelByCustomer(2, o.orderNumber())));
        // cancel restores everything
        Order c = e.svc.cancelByCustomer(1, o.orderNumber());
        check("cancel -> CANCELLED", c.status() == OrderStatus.CANCELLED);
        check("cancel restores stock", e.inv.find(1).get().available() == 20 && e.inv.find(1).get().reserved() == 0 && e.inv.find(2).get().available() == 10);
        check("cancel -> payment CANCELLED", e.pays.findByOrderNumber(o.orderNumber()).get().status() == PaymentStatus.CANCELLED);
        check("cancel undoes coupon redemption", e.coupons.redemptionCount() == 0 && e.coupons.findByCode("LUXE10").get().usedCount() == 0);
        check("double cancel rejected", ErrorCode.INVALID_TRANSITION == codeOf(() -> e.svc.cancelByCustomer(1, o.orderNumber())));
        check("tracking history", e.svc.tracking(1, o.orderNumber()).size() == 3);

        // ---- COD + admin lifecycle
        e = new Env(); e.cart.add(1, 2, 1);                                // 2900 -> shipping 120
        Order cod = e.svc.place(e.cmd(1, null, "cod", "k2"));
        check("COD: PENDING + COD_PENDING", cod.status() == OrderStatus.PENDING && e.pays.findByOrderNumber(cod.orderNumber()).get().status() == PaymentStatus.COD_PENDING);
        check("COD total includes ৳120 delivery", cod.total().equals(Money.of(3020)));
        check("illegal PENDING->DELIVERED", ErrorCode.INVALID_TRANSITION == codeOf(() -> e.svc.adminUpdateStatus(cod.orderNumber(), OrderStatus.DELIVERED, "admin")));
        e.svc.adminUpdateStatus(cod.orderNumber(), OrderStatus.CONFIRMED, "admin");
        e.svc.adminUpdateStatus(cod.orderNumber(), OrderStatus.PROCESSING, "admin");
        e.svc.adminUpdateStatus(cod.orderNumber(), OrderStatus.SHIPPED, "admin");
        check("SHIPPED commits sale", e.inv.find(2).get().sold() == 1 && e.inv.find(2).get().reserved() == 0);
        check("cancel after SHIPPED rejected", ErrorCode.INVALID_TRANSITION == codeOf(() -> e.svc.cancelByCustomer(1, cod.orderNumber())));
        e.svc.adminUpdateStatus(cod.orderNumber(), OrderStatus.OUT_FOR_DELIVERY, "admin");
        e.svc.adminUpdateStatus(cod.orderNumber(), OrderStatus.DELIVERED, "admin");
        check("DELIVERED reached", e.svc.get(1, cod.orderNumber()).status() == OrderStatus.DELIVERED);

        // ---- Validation errors
        e = new Env();
        final Env e1 = e;
        check("empty cart", ErrorCode.CART_EMPTY == codeOf(() -> e1.svc.place(e1.cmd(1, null, "cod", "x"))));
        e.cart.add(1, 2, 1);
        check("bad payment method", ErrorCode.INVALID_PAYMENT_METHOD == codeOf(() -> e1.svc.place(e1.cmd(1, null, "paypal", "x"))));
        check("unknown coupon", ErrorCode.COUPON_UNKNOWN == codeOf(() -> e1.svc.place(e1.cmd(1, "NOPE", "cod", "x"))));
        check("missing idempotency key", ErrorCode.VALIDATION_ERROR == codeOf(() -> e1.svc.place(e1.cmd(1, null, "cod", " "))));
        e.inv.find(2).get().adjust(-10, "sold out elsewhere", "admin");   // stock now 0, cart still holds 1
        check("checkout re-validates stock", ErrorCode.INSUFFICIENT_STOCK == codeOf(() -> e1.svc.place(e1.cmd(1, null, "cod", "y"))));
        check("failed checkout reserves nothing", e.inv.find(2).get().reserved() == 0 && e.orders.findAll().isEmpty());
        check("low/out of stock listed", e.invSvc.lowStock().stream().anyMatch(x -> x.variantId() == 2));
        check("admin adjust cannot go negative", ErrorCode.VALIDATION_ERROR == codeOf(() -> e1.invSvc.adjust(2, -5, "x", "admin")));
        e.invSvc.adjust(2, 10, "restock", "admin");
        check("inventory history has movements", e.invSvc.history(2).size() == 2);

        // ---- Rollback: payment save fails after stock+coupon were taken
        e = new Env(); final Env e2 = e;
        e.cart.add(1, 1, 2); e.pays.fail = true;
        try { e.svc.place(e.cmd(1, "LUXE10", "bkash", "r1")); check("rollback throws", false); } catch (IllegalStateException ex) { check("rollback throws", true); }
        check("rollback releases stock", e.inv.find(1).get().available() == 20 && e.inv.find(1).get().reserved() == 0);
        check("rollback restores coupon", e.coupons.findByCode("LUXE10").get().usedCount() == 0 && e.coupons.redemptionCount() == 0);
        check("rollback leaves no order", e.orders.findAll().isEmpty());
        check("cart kept after failed order", e.cart.view(1).lines().size() == 1);
        e.pays.fail = false;
        Order ok = e.svc.place(e.cmd(1, "LUXE10", "bkash", "r1"));
        check("retry after failure succeeds", ok.status() == OrderStatus.CONFIRMED && e.inv.find(1).get().reserved() == 2);

        // ---- Concurrency: same idempotency key, 12 simultaneous requests -> exactly 1 order
        e = new Env(); final Env e3 = e;
        e.cart.add(1, 1, 3);
        ExecutorService ex = Executors.newFixedThreadPool(12); CountDownLatch go = new CountDownLatch(1);
        List<Future<String>> fs = new ArrayList<>();
        for (int i = 0; i < 12; i++) fs.add(ex.submit(() -> { go.await(); try { return e3.svc.place(e3.cmd(1, null, "cod", "same")).orderNumber(); } catch (BusinessException b) { return "ERR:" + b.code(); } }));
        go.countDown(); Set<String> results = new HashSet<>(); for (Future<String> f : fs) results.add(f.get()); ex.shutdown();
        check("duplicate key -> exactly 1 order", e.orders.findAll().size() == 1);
        check("duplicate key -> stock reserved once", e.inv.find(1).get().reserved() == 3 && e.inv.find(1).get().available() == 17);
        check("duplicate key -> no stray errors", results.stream().noneMatch(r -> r.startsWith("ERR:") && !r.equals("ERR:CART_EMPTY")));

        // ---- Concurrency: 10 customers fight for last 4 units -> exactly 4 orders, stock never negative
        e = new Env(); final Env e4 = e; e.inv.put(new Inventory(1, 4, 1));
        for (int u = 1; u <= 10; u++) e.cart.add(u, 1, 1);
        ExecutorService ex2 = Executors.newFixedThreadPool(10); CountDownLatch go2 = new CountDownLatch(1);
        AtomicInteger won = new AtomicInteger(), lost = new AtomicInteger(); List<Future<?>> f2 = new ArrayList<>();
        for (int u = 1; u <= 10; u++) { final long cid = u; f2.add(ex2.submit(() -> { go2.await(); try { e4.svc.place(e4.cmd(cid, null, "cod", "k" + cid)); won.incrementAndGet(); } catch (BusinessException b) { if (b.code() == ErrorCode.INSUFFICIENT_STOCK) lost.incrementAndGet(); } return null; })); }
        go2.countDown(); for (Future<?> f : f2) f.get(); ex2.shutdown();
        check("last-stock race: exactly 4 win", won.get() == 4 && lost.get() == 6);
        check("last-stock race: never negative", e.inv.find(1).get().available() == 0 && e.inv.find(1).get().reserved() == 4 && e.orders.findAll().size() == 4);

        System.out.println("PASSED=" + pass + " FAILED=" + fail);
        System.exit(fail == 0 ? 0 : 1);
    }
}
