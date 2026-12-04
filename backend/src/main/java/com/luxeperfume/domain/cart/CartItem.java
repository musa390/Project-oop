package com.luxeperfume.domain.cart;
/** [ENC] No price stored on purpose: price is always re-read from the catalog. */
public class CartItem {
    private final long productId; private final long variantId; private int quantity;
    public CartItem(long productId, long variantId, int quantity) {
        this.productId = productId; this.variantId = variantId; setQuantity(quantity);
    }
    void setQuantity(int q) { if (q <= 0) throw new IllegalArgumentException("Quantity must be positive"); this.quantity = q; }
    public long productId() { return productId; }
    public long variantId() { return variantId; }
    public int quantity() { return quantity; }
}
