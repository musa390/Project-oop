package com.luxeperfume.domain.order;

import com.luxeperfume.domain.common.Money;
import com.fasterxml.jackson.annotation.JsonAutoDetect;
import java.time.Instant;
import java.util.*;

/** [ENC] Status changes only through transitionTo(), which enforces the state machine. */
@JsonAutoDetect(fieldVisibility=JsonAutoDetect.Visibility.ANY,getterVisibility=JsonAutoDetect.Visibility.NONE,isGetterVisibility=JsonAutoDetect.Visibility.NONE)
public class Order {
    private final String orderNumber; private final long customerId;
    private final CustomerSnapshot customer; private final AddressSnapshot address;
    private final List<OrderItem> items;
    private final Money subtotal, discount, shipping, tax, total;
    private final String couponCode, paymentMethod, idempotencyKey; private final Instant createdAt;
    private OrderStatus status = OrderStatus.PENDING;
    private final List<StatusChange> history = new ArrayList<>();

    public Order(String orderNumber, long customerId, CustomerSnapshot customer, AddressSnapshot address,
                 List<OrderItem> items, Money subtotal, Money discount, Money shipping, Money total,
                 String couponCode, String paymentMethod, String idempotencyKey, Instant createdAt) {
        this(orderNumber, customerId, customer, address, items, subtotal, discount, shipping, Money.ZERO,
                total, couponCode, paymentMethod, idempotencyKey, createdAt);
    }

    public Order(String orderNumber, long customerId, CustomerSnapshot customer, AddressSnapshot address,
                 List<OrderItem> items, Money subtotal, Money discount, Money shipping, Money tax, Money total,
                 String couponCode, String paymentMethod, String idempotencyKey, Instant createdAt) {
        if (items == null || items.isEmpty()) throw new IllegalArgumentException("Order needs items");
        this.orderNumber = orderNumber; this.customerId = customerId; this.customer = customer; this.address = address;
        this.items = List.copyOf(items); this.subtotal = subtotal; this.discount = discount; this.shipping = shipping; this.tax = tax;
        this.total = total; this.couponCode = couponCode; this.paymentMethod = paymentMethod;
        this.idempotencyKey = idempotencyKey; this.createdAt = createdAt;
        history.add(new StatusChange(OrderStatus.PENDING, "system", createdAt));
    }
    public synchronized void transitionTo(OrderStatus next, String actor, Instant at) {
        status = status.transitionTo(next);
        history.add(new StatusChange(next, actor, at));
    }
    public String orderNumber() { return orderNumber; }
    public long customerId() { return customerId; }
    public CustomerSnapshot customer() { return customer; }
    public AddressSnapshot address() { return address; }
    public List<OrderItem> items() { return items; }
    public Money subtotal() { return subtotal; }
    public Money discount() { return discount; }
    public Money shipping() { return shipping; }
    public Money tax() { return tax; }
    public Money total() { return total; }
    public String couponCode() { return couponCode; }
    public String paymentMethod() { return paymentMethod; }
    public String idempotencyKey() { return idempotencyKey; }
    public Instant createdAt() { return createdAt; }
    public synchronized OrderStatus status() { return status; }
    public synchronized List<StatusChange> history() { return List.copyOf(history); }
}
