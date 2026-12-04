package com.luxeperfume.domain.inventory;

import com.fasterxml.jackson.annotation.JsonAutoDetect;
import java.time.Instant;
import java.util.*;

/**
 * [ENC] Per-variant stock. All fields private; stock changes only through the methods below,
 * each of which validates and records a StockMovement.
 * Methods are synchronized for in-JVM safety. In the JPA layer the same row must ALSO be protected
 * with PESSIMISTIC_WRITE (or @Version + retry) because multiple app instances may run.
 */
@JsonAutoDetect(fieldVisibility=JsonAutoDetect.Visibility.ANY,getterVisibility=JsonAutoDetect.Visibility.NONE,isGetterVisibility=JsonAutoDetect.Visibility.NONE)
public class Inventory {
    private final long variantId;
    private int available;
    private int reserved;
    private int sold;
    private final int lowStockThreshold;
    private final List<StockMovement> history = new ArrayList<>();

    public Inventory(long variantId, int available, int lowStockThreshold) {
        this(variantId,available,0,0,lowStockThreshold,List.of());
    }
    /** Persistence hydration constructor: the values originate from the locked inventory row. */
    public Inventory(long variantId,int available,int reserved,int sold,int lowStockThreshold,List<StockMovement> history) {
        if(available<0||reserved<0||sold<0||lowStockThreshold<0) throw new IllegalArgumentException("negative stock state");
        this.variantId=variantId;this.available=available;this.reserved=reserved;this.sold=sold;
        this.lowStockThreshold=lowStockThreshold;this.history.addAll(history==null?List.of():history);
    }

    public synchronized void reserve(int qty, String orderRef, String actor) {
        positive(qty);
        if (available < qty) throw new InsufficientStockException("Insufficient stock for variant " + variantId);
        move(-qty, "RESERVE", orderRef, actor);
        reserved += qty;
    }
    public synchronized void release(int qty, String orderRef, String actor) {
        positive(qty);
        if (qty > reserved) throw new IllegalArgumentException("Cannot release more than reserved");
        reserved -= qty;
        move(qty, "RELEASE", orderRef, actor);
    }
    /** reserved -> sold (e.g. order confirmed/shipped). Available is unchanged. */
    public synchronized void commitSale(int qty, String orderRef, String actor) {
        positive(qty);
        if (qty > reserved) throw new IllegalArgumentException("Cannot commit more than reserved");
        reserved -= qty; sold += qty;
        history.add(new StockMovement(variantId, available, 0, available, "SALE_COMMIT", orderRef, actor, Instant.now()));
    }
    /** Cancellation/return after the sale was committed. */
    public synchronized void restockSold(int qty, String orderRef, String actor) {
        positive(qty);
        if (qty > sold) throw new IllegalArgumentException("Cannot restock more than sold");
        sold -= qty;
        move(qty, "RESTOCK", orderRef, actor);
    }
    public synchronized void adjust(int delta, String reason, String actor) {
        if (delta == 0) throw new IllegalArgumentException("delta must be non-zero");
        if (available + delta < 0) throw new IllegalArgumentException("Adjustment would make stock negative");
        move(delta, "ADJUST:" + reason, null, actor);
    }

    private void move(int delta, String reason, String ref, String actor) {
        int prev = available; available += delta;
        history.add(new StockMovement(variantId, prev, delta, available, reason, ref, actor, Instant.now()));
    }
    private static void positive(int q) { if (q <= 0) throw new IllegalArgumentException("Quantity must be positive"); }

    public synchronized int available() { return available; }
    public synchronized int reserved() { return reserved; }
    public synchronized int sold() { return sold; }
    public synchronized boolean isOutOfStock() { return available == 0; }
    public synchronized boolean isLowStock() { return available > 0 && available <= lowStockThreshold; }
    public synchronized List<StockMovement> history() { return List.copyOf(history); }
    public long variantId() { return variantId; }
}
