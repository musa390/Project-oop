package com.luxeperfume.application.order;

import com.luxeperfume.application.checkout.*;
import com.luxeperfume.application.common.*;
import com.luxeperfume.application.port.*;
import com.luxeperfume.domain.coupon.Coupon;
import com.luxeperfume.domain.inventory.*;
import com.luxeperfume.domain.notification.*;
import com.luxeperfume.domain.order.*;
import com.luxeperfume.domain.payment.*;
import java.time.Clock;
import java.util.*;

/**
 * Order lifecycle. In Spring this whole class runs inside ONE @Transactional boundary (see
 * TransactionalOrderFacade): the DB rolls everything back on failure. The explicit compensation below
 * does the same for non-transactional adapters (in-memory tests) so behaviour is identical.
 *
 * Stock model: reserved at order creation, committed (sold) at SHIPPED, released on cancel (only possible before SHIPPED).
 * Order status after creation: DEMO_CONFIRMED payment -> CONFIRMED; COD -> PENDING until admin confirms.
 */
public class OrderService {
    private final CartRepository carts; private final CheckoutService checkout; private final InventoryRepository inventory;
    private final CouponRepository coupons; private final OrderRepository orders; private final PaymentRepository payments;
    private final PaymentMethodRegistry methods; private final NotificationService notifier; private final Clock clock;

    public OrderService(CartRepository carts, CheckoutService checkout, InventoryRepository inventory, CouponRepository coupons,
                        OrderRepository orders, PaymentRepository payments, PaymentMethodRegistry methods,
                        NotificationService notifier, Clock clock) {
        this.carts = carts; this.checkout = checkout; this.inventory = inventory; this.coupons = coupons;
        this.orders = orders; this.payments = payments; this.methods = methods; this.notifier = notifier; this.clock = clock;
    }

    public Order place(PlaceOrderCommand c) {
        if (c.idempotencyKey() == null || c.idempotencyKey().isBlank())
            throw new BusinessException(ErrorCode.VALIDATION_ERROR, "Idempotency key required");
        Optional<Order> prior = orders.findByIdempotencyKey(c.customerId(), c.idempotencyKey());
        if (prior.isPresent()) return prior.get();

        PaymentMethod method;
        try { method = methods.get(c.paymentMethodCode()); }
        catch (IllegalArgumentException e) { throw new BusinessException(ErrorCode.INVALID_PAYMENT_METHOD, e.getMessage()); }

        PricedCart pc;
        try { pc = checkout.price(c.customerId(), c.couponCode()); }
        catch (BusinessException e) {
            if (e.code() == ErrorCode.CART_EMPTY) {              // a concurrent retry may already have placed it
                Optional<Order> again = orders.findByIdempotencyKey(c.customerId(), c.idempotencyKey());
                if (again.isPresent()) return again.get();
            }
            throw e;
        }

        String number = orders.nextOrderNumber();
        String actor = "customer:" + c.customerId();
        List<Integer> order = new ArrayList<>();
        List<long[]> reserved = new ArrayList<>();                // {variantId, qty}
        boolean redeemed = false, stored = false;
        try {
            // Reserve in variantId order so concurrent orders cannot deadlock on each other.
            List<Integer> idx = new ArrayList<>(); for (int i = 0; i < pc.lines().size(); i++) idx.add(i);
            idx.sort(Comparator.comparingLong(i -> pc.lines().get(i).variantId()));
            for (int i : idx) {
                var line = pc.lines().get(i);
                Inventory inv = inventory.find(line.variantId()).orElseThrow(() -> new BusinessException(ErrorCode.INVENTORY_NOT_FOUND, "No inventory row"));
                inv.reserve(line.quantity(), number, actor); inventory.save(inv);
                reserved.add(new long[]{line.variantId(), line.quantity()});
            }
            Coupon coupon = pc.coupon();
            if (coupon != null) { coupon.redeem(); redeemed = true; }

            List<OrderItem> items = new ArrayList<>();
            for (int i = 0; i < pc.lines().size(); i++) {
                var l = pc.lines().get(i); var v = pc.variants().get(i);
                items.add(new OrderItem(v.variantId(), v.productId(), v.productName(), v.sku(), v.ml(), l.unitPrice(), l.quantity()));
            }
            var t = pc.totals();
            Order o = new Order(number, c.customerId(), c.customer(), c.address(), items, t.subtotal(), t.discount(), t.shipping(), t.tax(), t.total(),
                    coupon == null ? null : coupon.code(), method.code(), c.idempotencyKey(), clock.instant());

            Order winner = orders.saveIfKeyAbsent(o);
            if (winner != o) { rollback(reserved, number, actor, redeemed ? coupon : null); return winner; }
            stored = true;

            PaymentResult pr = method.process(new PaymentRequest(number, t.total()));
            payments.save(new PaymentRecord(UUID.randomUUID().toString(), number, pr, clock.instant()));
            if (coupon != null) coupons.recordRedemption(coupon.code(), c.customerId(), number);
            if (pr.status() == PaymentStatus.DEMO_CONFIRMED) o.transitionTo(OrderStatus.CONFIRMED, "system", clock.instant());
            orders.save(o);
            var cart = carts.findOrCreate(c.customerId()); cart.clear(); carts.save(cart);

            notify(NotificationEvent.ORDER_CREATED, o, "Order " + number + " received");
            if (o.status() == OrderStatus.CONFIRMED) notify(NotificationEvent.ORDER_CONFIRMED, o, "Order " + number + " confirmed");
            return o;
        } catch (InsufficientStockException e) {
            rollback(reserved, number, actor, redeemed ? pc.coupon() : null); if (stored) orders.remove(number);
            throw new BusinessException(ErrorCode.INSUFFICIENT_STOCK, e.getMessage());
        } catch (RuntimeException e) {
            rollback(reserved, number, actor, redeemed ? pc.coupon() : null); if (stored) orders.remove(number);
            throw e;
        }
    }

    public Order cancelByCustomer(long customerId, String orderNumber) { return cancel(ownedOrder(customerId, orderNumber), "customer:" + customerId); }

    public Order adminUpdateStatus(String orderNumber, OrderStatus next, String actor) {
        Order o = orders.findByNumber(orderNumber).orElseThrow(() -> new BusinessException(ErrorCode.ORDER_NOT_FOUND, "Order not found"));
        if (next == OrderStatus.CANCELLED) return cancel(o, actor);
        try { o.transitionTo(next, actor, clock.instant()); }
        catch (IllegalStateException e) { throw new BusinessException(ErrorCode.INVALID_TRANSITION, e.getMessage()); }
        if (next == OrderStatus.SHIPPED) {
            for (OrderItem it : o.items()) { Inventory inv = inventory.find(it.variantId()).orElseThrow(); inv.commitSale(it.quantity(), orderNumber, actor); inventory.save(inv); }
            notify(NotificationEvent.ORDER_SHIPPED, o, "Order " + orderNumber + " shipped");
        } else if (next == OrderStatus.CONFIRMED) notify(NotificationEvent.ORDER_CONFIRMED, o, "Order " + orderNumber + " confirmed");
        orders.save(o);
        return o;
    }

    private Order cancel(Order o, String actor) {
        try { o.transitionTo(OrderStatus.CANCELLED, actor, clock.instant()); }
        catch (IllegalStateException e) { throw new BusinessException(ErrorCode.INVALID_TRANSITION, "Order can no longer be cancelled"); }
        for (OrderItem it : o.items()) { Inventory inv = inventory.find(it.variantId()).orElseThrow(); inv.release(it.quantity(), o.orderNumber(), actor); inventory.save(inv); }
        payments.findByOrderNumber(o.orderNumber()).ifPresent(p -> { p.cancel(); payments.save(p); });
        if (o.couponCode() != null) {
            coupons.findByCode(o.couponCode()).ifPresent(Coupon::undoRedeem);
            coupons.removeRedemption(o.couponCode(), o.customerId(), o.orderNumber());
        }
        orders.save(o);
        notify(NotificationEvent.ORDER_CANCELLED, o, "Order " + o.orderNumber() + " cancelled");
        return o;
    }

    public Order get(long customerId, String orderNumber) { return ownedOrder(customerId, orderNumber); }
    public List<Order> listForCustomer(long customerId) { return orders.findByCustomer(customerId); }
    public List<StatusChange> tracking(long customerId, String orderNumber) { return ownedOrder(customerId, orderNumber).history(); }
    public List<Order> listAll() { return orders.findAll(); }
    public List<PaymentRecord> listPayments() { return payments.findAll(); }

    private Order ownedOrder(long customerId, String n) {
        return orders.findByNumber(n).filter(o -> o.customerId() == customerId)
                .orElseThrow(() -> new BusinessException(ErrorCode.ORDER_NOT_FOUND, "Order not found"));   // same error: never reveals others' orders
    }
    private void rollback(List<long[]> reserved, String number, String actor, Coupon redeemed) {
        for (long[] r : reserved) inventory.find(r[0]).ifPresent(inv -> { inv.release((int) r[1], number, actor + ":rollback"); inventory.save(inv); });
        if (redeemed != null) redeemed.undoRedeem();
    }
    private void notify(NotificationEvent e, Order o, String subject) {
        try { notifier.send(new NotificationMessage(e, o.customer().email(), subject, subject + " - total " + o.total())); }
        catch (RuntimeException ignored) { /* notification must never break the order workflow */ }
    }
}
