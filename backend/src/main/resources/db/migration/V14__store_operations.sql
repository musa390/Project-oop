ALTER TABLE orders
    ADD COLUMN tax DECIMAL(12,2) NOT NULL DEFAULT 0.00 AFTER shipping;

ALTER TABLE banners
    ADD COLUMN starts_at TIMESTAMP(3) NULL,
    ADD COLUMN ends_at TIMESTAMP(3) NULL;

ALTER TABLE contact_messages
    ADD COLUMN subject VARCHAR(120) NOT NULL DEFAULT 'Contact message' AFTER email,
    ADD COLUMN phone VARCHAR(24) NULL AFTER subject,
    ADD COLUMN read_at TIMESTAMP(3) NULL;

CREATE TABLE store_settings (
    id TINYINT PRIMARY KEY,
    store_name VARCHAR(120) NOT NULL,
    contact_email VARCHAR(160) NOT NULL DEFAULT '',
    contact_phone VARCHAR(30) NOT NULL DEFAULT '',
    contact_address VARCHAR(255) NOT NULL DEFAULT '',
    logo_url VARCHAR(500) NOT NULL DEFAULT '',
    currency_code CHAR(3) NOT NULL DEFAULT 'BDT',
    currency_symbol VARCHAR(8) NOT NULL DEFAULT '৳',
    shipping_fee DECIMAL(12,2) NOT NULL DEFAULT 120.00,
    free_shipping_threshold DECIMAL(12,2) NOT NULL DEFAULT 8000.00,
    tax_rate DECIMAL(5,2) NOT NULL DEFAULT 0.00,
    CONSTRAINT chk_store_settings_singleton CHECK (id = 1),
    CONSTRAINT chk_store_settings_tax CHECK (tax_rate >= 0 AND tax_rate <= 100),
    CONSTRAINT chk_store_settings_amounts CHECK (shipping_fee >= 0 AND free_shipping_threshold >= 0)
);

INSERT INTO store_settings
    (id, store_name, currency_code, currency_symbol, shipping_fee, free_shipping_threshold, tax_rate)
VALUES
    (1, 'LUXE PERFUME', 'BDT', '৳', 120.00, 8000.00, 0.00);
