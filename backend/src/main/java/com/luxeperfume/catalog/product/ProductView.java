package com.luxeperfume.catalog.product;

import java.math.BigDecimal;
import java.util.List;

public record ProductView(
    Long id, String slug, String name, String brand, String gender,
    String collection, String category, BigDecimal price, BigDecimal oldPrice,
    String description, String image, List<String> images, String badge,
    BigDecimal rating, int reviewCount, List<String> topNotes,
    List<String> heartNotes, List<String> baseNotes, String fragranceFamily,
    String longevity, String sillage, int stock, List<VariantView> variants,
    boolean active, boolean featured
) {
    public record VariantView(Long id, String sku, int sizeMl, BigDecimal price, int stock, boolean active) {}
}
