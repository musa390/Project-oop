package com.luxeperfume.application.cart;
import com.luxeperfume.domain.common.Money;
import java.util.List;
public record CartView(List<Line> lines, Money subtotal) {
    public record Line(long productId, long variantId, String productName, String sku, int ml,
                       Money unitPrice, int quantity, Money lineTotal, int availableStock) {}
}
