package com.luxeperfume.application.settings;

import java.math.BigDecimal;

public record StoreSettings(
        String storeName,
        String contactEmail,
        String contactPhone,
        String contactAddress,
        String logoUrl,
        String currencyCode,
        String currencySymbol,
        BigDecimal shippingFee,
        BigDecimal freeShippingThreshold,
        BigDecimal taxRate) {
    public static StoreSettings defaults() {
        return new StoreSettings("LUXE PERFUME", "", "", "", "", "BDT", "৳",
                BigDecimal.valueOf(120), BigDecimal.valueOf(8000), BigDecimal.ZERO);
    }
}
