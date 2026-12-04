package com.luxeperfume.application.port;
import com.luxeperfume.domain.common.Money;
/** Catalog view owned by Member 2. price is the authoritative DB price. */
public record VariantInfo(long variantId, long productId, String productName, String sku, int ml,
                          Money price, boolean productActive, boolean variantActive) {}
