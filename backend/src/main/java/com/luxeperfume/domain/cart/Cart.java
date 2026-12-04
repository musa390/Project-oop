package com.luxeperfume.domain.cart;
import java.util.*;
/** [ENC] One cart per customer; one line per variant (duplicates merge). */
public class Cart {
    private final long customerId;
    private final Map<Long, CartItem> items = new LinkedHashMap<>();
    public Cart(long customerId) { this.customerId = customerId; }
    public long customerId() { return customerId; }
    public synchronized void add(long productId, long variantId, int qty) {
        CartItem e = items.get(variantId);
        if (e == null) items.put(variantId, new CartItem(productId, variantId, qty));
        else e.setQuantity(e.quantity() + qty);
    }
    public synchronized void setQuantity(long variantId, int qty) {
        CartItem e = items.get(variantId);
        if (e == null) throw new NoSuchElementException("Item not in cart");
        e.setQuantity(qty);
    }
    public synchronized boolean remove(long variantId) { return items.remove(variantId) != null; }
    public synchronized void clear() { items.clear(); }
    public synchronized boolean isEmpty() { return items.isEmpty(); }
    public synchronized int quantityOf(long variantId) { CartItem e = items.get(variantId); return e == null ? 0 : e.quantity(); }
    public synchronized List<CartItem> items() { return List.copyOf(items.values()); }
}
