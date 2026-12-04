package com.luxeperfume.catalog.product;

import java.math.BigDecimal;
import java.util.List;

public record ProductWrite(
    String name, String slug, String description, BigDecimal price, BigDecimal oldPrice,
    String brand, String category, String collection, String gender, String fragranceFamily,
    String badge, String longevity, String sillage,
    List<String> topNotes, List<String> heartNotes, List<String> baseNotes,
    List<String> images, List<VariantWrite> variants, boolean active, boolean featured
) {
    public record VariantWrite(String sku, Integer sizeMl, BigDecimal price, Integer stock, boolean active) {}
}
