package com.luxeperfume.application.settings;

import java.sql.ResultSet;
import java.sql.SQLException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class StoreSettingsService {
    private static final String SELECT = """
            SELECT store_name, contact_email, contact_phone, contact_address, logo_url,
                   currency_code, currency_symbol, shipping_fee, free_shipping_threshold, tax_rate
            FROM store_settings WHERE id = 1
            """;

    private final JdbcTemplate jdbc;

    public StoreSettingsService(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @Transactional(readOnly = true)
    public StoreSettings current() {
        return jdbc.queryForObject(SELECT, (rs, row) -> map(rs));
    }

    @Transactional
    public StoreSettings update(StoreSettings settings) {
        int updated = jdbc.update("""
                UPDATE store_settings
                SET store_name=?, contact_email=?, contact_phone=?, contact_address=?, logo_url=?,
                    currency_code=?, currency_symbol=?, shipping_fee=?, free_shipping_threshold=?, tax_rate=?
                WHERE id=1
                """, settings.storeName(), settings.contactEmail(), settings.contactPhone(),
                settings.contactAddress(), settings.logoUrl(), settings.currencyCode(),
                settings.currencySymbol(), settings.shippingFee(), settings.freeShippingThreshold(),
                settings.taxRate());
        if (updated != 1) {
            throw new IllegalStateException("Store settings row is missing; apply the store operations migration.");
        }
        return current();
    }

    private StoreSettings map(ResultSet rs) throws SQLException {
        return new StoreSettings(rs.getString("store_name"), rs.getString("contact_email"),
                rs.getString("contact_phone"), rs.getString("contact_address"), rs.getString("logo_url"),
                rs.getString("currency_code"), rs.getString("currency_symbol"),
                rs.getBigDecimal("shipping_fee"), rs.getBigDecimal("free_shipping_threshold"),
                rs.getBigDecimal("tax_rate"));
    }
}
