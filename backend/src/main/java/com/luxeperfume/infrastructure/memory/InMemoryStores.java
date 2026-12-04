package com.luxeperfume.infrastructure.memory;

import com.luxeperfume.application.port.*;
import com.luxeperfume.domain.cart.Cart;
import com.luxeperfume.domain.coupon.Coupon;
import com.luxeperfume.domain.inventory.Inventory;
import com.luxeperfume.domain.order.Order;
import com.luxeperfume.domain.payment.PaymentRecord;
import com.luxeperfume.domain.wishlist.Wishlist;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

/** Dev/test adapters. Production uses JPA adapters (blocked on Member 4's schema). */
public final class InMemoryStores {
    private InMemoryStores() {}

    public static class Catalog implements CatalogPort {
        private final Map<Long, VariantInfo> map = new ConcurrentHashMap<>();
        public void put(VariantInfo v) { map.put(v.variantId(), v); }
        @Override public Optional<VariantInfo> findVariant(long id) { return Optional.ofNullable(map.get(id)); }
    }
    public static class Carts implements CartRepository {
        private final Map<Long, Cart> map = new ConcurrentHashMap<>();
        @Override public Cart findOrCreate(long id) { return map.computeIfAbsent(id, Cart::new); }
        @Override public void save(Cart c) { map.put(c.customerId(), c); }
    }
    public static class Wishlists implements WishlistRepository {
        private final Map<Long, Wishlist> map = new ConcurrentHashMap<>();
        @Override public Wishlist findOrCreate(long id) { return map.computeIfAbsent(id, Wishlist::new); }
        @Override public void save(Wishlist w) { map.put(w.customerId(), w); }
    }
    public static class Inventories implements InventoryRepository {
        private final Map<Long, Inventory> map = new ConcurrentHashMap<>();
        public void put(Inventory i) { map.put(i.variantId(), i); }
        @Override public Optional<Inventory> find(long id) { return Optional.ofNullable(map.get(id)); }
        @Override public List<Inventory> findAll() { return new ArrayList<>(map.values()); }
        @Override public void save(Inventory i) { map.put(i.variantId(), i); }
    }
    public static class Coupons implements CouponRepository {
        private final Map<String, Coupon> map = new ConcurrentHashMap<>();
        private final List<String> redemptions = Collections.synchronizedList(new ArrayList<>());
        public void put(Coupon c) { map.put(c.code(), c); }
        @Override public Optional<Coupon> findByCode(String code) { return Optional.ofNullable(map.get(code.toUpperCase())); }
        @Override public int customerUses(String code, long cid) { String p = code + "|" + cid + "|"; synchronized (redemptions) { return (int) redemptions.stream().filter(s -> s.startsWith(p)).count(); } }
        @Override public void recordRedemption(String code, long cid, String o) { redemptions.add(code + "|" + cid + "|" + o); }
        @Override public void removeRedemption(String code, long cid, String o) { redemptions.remove(code + "|" + cid + "|" + o); }
        public int redemptionCount() { return redemptions.size(); }
    }
    public static class Orders implements OrderRepository {
        private final Map<String, Order> byNumber = new LinkedHashMap<>();
        private final Map<String, Order> byKey = new HashMap<>();
        private final AtomicLong seq = new AtomicLong(1000);
        @Override public String nextOrderNumber() { return "LUXE-" + seq.incrementAndGet(); }
        @Override public synchronized Optional<Order> findByIdempotencyKey(long cid, String k) { return Optional.ofNullable(byKey.get(cid + "|" + k)); }
        @Override public synchronized Order saveIfKeyAbsent(Order o) {
            String key = o.customerId() + "|" + o.idempotencyKey();
            Order ex = byKey.get(key); if (ex != null) return ex;
            byKey.put(key, o); byNumber.put(o.orderNumber(), o); return o;
        }
        @Override public synchronized void save(Order o) { byNumber.put(o.orderNumber(), o); }
        @Override public synchronized Optional<Order> findByNumber(String n) { return Optional.ofNullable(byNumber.get(n)); }
        @Override public synchronized List<Order> findByCustomer(long cid) { return byNumber.values().stream().filter(o -> o.customerId() == cid).toList(); }
        @Override public synchronized List<Order> findAll() { return List.copyOf(byNumber.values()); }
        @Override public synchronized void remove(String n) { Order o = byNumber.remove(n); if (o != null) byKey.remove(o.customerId() + "|" + o.idempotencyKey()); }
    }
    public static class Payments implements PaymentRepository {
        protected final Map<String, PaymentRecord> map = new LinkedHashMap<>();
        @Override public synchronized void save(PaymentRecord p) { map.put(p.orderNumber(), p); }
        @Override public synchronized Optional<PaymentRecord> findByOrderNumber(String n) { return Optional.ofNullable(map.get(n)); }
        @Override public synchronized List<PaymentRecord> findAll() { return List.copyOf(map.values()); }
    }
}
