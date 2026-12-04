package com.luxeperfume.domain.order;

import java.util.*;

/** Order state machine. Cancellation is allowed only before SHIPPED (assumption: confirm with owner). */
public enum OrderStatus {
    PENDING, CONFIRMED, PROCESSING, SHIPPED, OUT_FOR_DELIVERY, DELIVERED, CANCELLED;

    private static final Map<OrderStatus, Set<OrderStatus>> ALLOWED = new EnumMap<>(OrderStatus.class);
    static {
        ALLOWED.put(PENDING, EnumSet.of(CONFIRMED, CANCELLED));
        ALLOWED.put(CONFIRMED, EnumSet.of(PROCESSING, CANCELLED));
        ALLOWED.put(PROCESSING, EnumSet.of(SHIPPED, CANCELLED));
        ALLOWED.put(SHIPPED, EnumSet.of(OUT_FOR_DELIVERY));
        ALLOWED.put(OUT_FOR_DELIVERY, EnumSet.of(DELIVERED));
        ALLOWED.put(DELIVERED, EnumSet.noneOf(OrderStatus.class));
        ALLOWED.put(CANCELLED, EnumSet.noneOf(OrderStatus.class));
    }
    public boolean canTransitionTo(OrderStatus next) { return ALLOWED.get(this).contains(next); }
    public OrderStatus transitionTo(OrderStatus next) {
        if (!canTransitionTo(next)) throw new IllegalStateException("Illegal order transition " + this + " -> " + next);
        return next;
    }
}
