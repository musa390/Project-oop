package com.luxeperfume.application.cart;

import com.luxeperfume.application.common.*;
import com.luxeperfume.application.port.*;
import com.luxeperfume.domain.cart.*;
import com.luxeperfume.domain.common.Money;
import com.luxeperfume.domain.inventory.Inventory;
import java.util.*;

/** customerId always comes from the authenticated principal, so a customer can only reach their own cart. */
public class CartService {
    private final CartRepository carts; private final CatalogPort catalog; private final InventoryRepository inventory;
    public CartService(CartRepository c, CatalogPort cat, InventoryRepository i) { carts = c; catalog = cat; inventory = i; }

    public CartView view(long customerId) {
        Cart cart = carts.findOrCreate(customerId);
        List<CartView.Line> lines = new ArrayList<>(); Money sub = Money.ZERO;
        for (CartItem it : cart.items()) {
            Optional<VariantInfo> v = catalog.findVariant(it.variantId());
            if (v.isEmpty()) continue;
            int avail = inventory.find(it.variantId()).map(Inventory::available).orElse(0);
            Money lt = v.get().price().times(it.quantity());
            lines.add(new CartView.Line(v.get().productId(), v.get().variantId(), v.get().productName(), v.get().sku(),
                    v.get().ml(), v.get().price(), it.quantity(), lt, avail));
            sub = sub.add(lt);
        }
        return new CartView(lines, sub);
    }

    public CartView add(long customerId, long variantId, int qty) {
        if (qty <= 0) throw new BusinessException(ErrorCode.VALIDATION_ERROR, "Quantity must be positive");
        VariantInfo v = requireActive(variantId);
        Cart cart = carts.findOrCreate(customerId);
        requireStock(variantId, cart.quantityOf(variantId) + qty);
        cart.add(v.productId(), variantId, qty);
        carts.save(cart);
        return view(customerId);
    }

    public CartView update(long customerId, long variantId, int qty) {
        if (qty <= 0) throw new BusinessException(ErrorCode.VALIDATION_ERROR, "Quantity must be positive; use remove to delete");
        requireActive(variantId);
        Cart cart = carts.findOrCreate(customerId);
        if (cart.quantityOf(variantId) == 0) throw new BusinessException(ErrorCode.VARIANT_NOT_FOUND, "Item not in cart");
        requireStock(variantId, qty);
        cart.setQuantity(variantId, qty);
        carts.save(cart);
        return view(customerId);
    }

    public CartView remove(long customerId, long variantId) {
        Cart cart = carts.findOrCreate(customerId); cart.remove(variantId); carts.save(cart); return view(customerId);
    }
    public CartView clear(long customerId) { Cart cart = carts.findOrCreate(customerId); cart.clear(); carts.save(cart); return view(customerId); }

    /** Guest (browser) cart -> server cart after login. Quantities are capped to stock; the caller deletes the
     *  guest cart only after this returns successfully. */
    public MergeResult merge(long customerId, List<GuestLine> guest) {
        Cart cart = carts.findOrCreate(customerId);
        List<Long> adjusted = new ArrayList<>(), skipped = new ArrayList<>();
        for (GuestLine g : guest) {
            if (g.quantity() <= 0) { skipped.add(g.variantId()); continue; }
            Optional<VariantInfo> v = catalog.findVariant(g.variantId());
            if (v.isEmpty() || !v.get().productActive() || !v.get().variantActive()) { skipped.add(g.variantId()); continue; }
            int avail = inventory.find(g.variantId()).map(Inventory::available).orElse(0);
            int want = cart.quantityOf(g.variantId()) + g.quantity();
            int allowed = Math.min(want, avail);
            int toAdd = allowed - cart.quantityOf(g.variantId());
            if (toAdd <= 0) { skipped.add(g.variantId()); continue; }
            if (toAdd < g.quantity()) adjusted.add(g.variantId());
            cart.add(v.get().productId(), g.variantId(), toAdd);
        }
        carts.save(cart);
        return new MergeResult(view(customerId), adjusted, skipped);
    }

    private VariantInfo requireActive(long variantId) {
        VariantInfo v = catalog.findVariant(variantId).orElseThrow(() -> new BusinessException(ErrorCode.VARIANT_NOT_FOUND, "Variant not found"));
        if (!v.productActive() || !v.variantActive()) throw new BusinessException(ErrorCode.VARIANT_INACTIVE, "Variant is not available");
        return v;
    }
    private void requireStock(long variantId, int wanted) {
        int avail = inventory.find(variantId).map(Inventory::available).orElse(0);
        if (wanted > avail) throw new BusinessException(ErrorCode.INSUFFICIENT_STOCK, "Only " + avail + " in stock");
    }
}
