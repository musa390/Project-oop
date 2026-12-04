package com.luxeperfume.domain.wishlist;
import java.util.*;
/** [ENC] Set semantics prevent duplicates. A wishlist never reserves stock. */
public class Wishlist {
    private final long customerId; private final Set<Long> productIds = new LinkedHashSet<>();
    public Wishlist(long customerId) { this.customerId = customerId; }
    public long customerId() { return customerId; }
    public synchronized boolean add(long productId) { return productIds.add(productId); }
    public synchronized boolean remove(long productId) { return productIds.remove(productId); }
    public synchronized List<Long> productIds() { return List.copyOf(productIds); }
}
