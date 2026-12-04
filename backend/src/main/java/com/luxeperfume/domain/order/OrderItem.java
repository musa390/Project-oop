package com.luxeperfume.domain.order;
import com.luxeperfume.domain.common.Money;
/** Snapshot: later product renames/price changes never alter an old order. */
public record OrderItem(long variantId, long productId, String productName, String sku, int ml, Money unitPrice, int quantity) {
    public Money lineTotal() { return unitPrice.times(quantity); }
}
