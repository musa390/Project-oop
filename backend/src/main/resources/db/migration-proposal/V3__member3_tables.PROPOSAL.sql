-- PROPOSAL ONLY. Member 4 owns the authoritative Flyway history; rename/merge into their numbering.
-- Assumes users(id), product_variants(id) exist (Member 2/4). Money = DECIMAL(12,2). Engine InnoDB.
CREATE TABLE inventory (
  variant_id BIGINT PRIMARY KEY, available_qty INT NOT NULL, reserved_qty INT NOT NULL DEFAULT 0, sold_qty INT NOT NULL DEFAULT 0,
  low_stock_threshold INT NOT NULL DEFAULT 3, version BIGINT NOT NULL DEFAULT 0,
  CONSTRAINT ck_inv_nonneg CHECK (available_qty >= 0 AND reserved_qty >= 0 AND sold_qty >= 0),
  CONSTRAINT fk_inv_variant FOREIGN KEY (variant_id) REFERENCES product_variants(id));
CREATE TABLE inventory_movements (
  id BIGINT AUTO_INCREMENT PRIMARY KEY, variant_id BIGINT NOT NULL, previous_qty INT NOT NULL, changed_qty INT NOT NULL, new_qty INT NOT NULL,
  reason VARCHAR(60) NOT NULL, order_number VARCHAR(30) NULL, actor VARCHAR(60) NOT NULL, created_at TIMESTAMP(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
  INDEX ix_mov_variant (variant_id, created_at), CONSTRAINT fk_mov_variant FOREIGN KEY (variant_id) REFERENCES product_variants(id));
CREATE TABLE carts (id BIGINT AUTO_INCREMENT PRIMARY KEY, customer_id BIGINT NOT NULL UNIQUE, updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  CONSTRAINT fk_cart_user FOREIGN KEY (customer_id) REFERENCES users(id));
CREATE TABLE cart_items (cart_id BIGINT NOT NULL, product_id BIGINT NOT NULL, variant_id BIGINT NOT NULL, quantity INT NOT NULL,
  PRIMARY KEY (cart_id, variant_id), CONSTRAINT ck_ci_qty CHECK (quantity > 0),
  CONSTRAINT fk_ci_cart FOREIGN KEY (cart_id) REFERENCES carts(id) ON DELETE CASCADE, CONSTRAINT fk_ci_variant FOREIGN KEY (variant_id) REFERENCES product_variants(id));
CREATE TABLE wishlists (id BIGINT AUTO_INCREMENT PRIMARY KEY, customer_id BIGINT NOT NULL UNIQUE, CONSTRAINT fk_wl_user FOREIGN KEY (customer_id) REFERENCES users(id));
CREATE TABLE wishlist_items (wishlist_id BIGINT NOT NULL, product_id BIGINT NOT NULL, PRIMARY KEY (wishlist_id, product_id),
  CONSTRAINT fk_wli_wl FOREIGN KEY (wishlist_id) REFERENCES wishlists(id) ON DELETE CASCADE);
CREATE TABLE coupons (code VARCHAR(40) PRIMARY KEY, type VARCHAR(12) NOT NULL, value DECIMAL(12,2) NOT NULL, max_discount DECIMAL(12,2) NULL,
  min_order DECIMAL(12,2) NOT NULL DEFAULT 0, expires_at TIMESTAMP NULL, usage_limit INT NULL, per_customer_limit INT NOT NULL DEFAULT 2147483647,
  used_count INT NOT NULL DEFAULT 0, active BOOLEAN NOT NULL DEFAULT TRUE);
CREATE TABLE coupon_redemptions (id BIGINT AUTO_INCREMENT PRIMARY KEY, coupon_code VARCHAR(40) NOT NULL, customer_id BIGINT NOT NULL, order_number VARCHAR(30) NOT NULL,
  UNIQUE KEY uq_redeem_order (coupon_code, order_number), INDEX ix_redeem_cust (coupon_code, customer_id),
  CONSTRAINT fk_red_coupon FOREIGN KEY (coupon_code) REFERENCES coupons(code));
CREATE TABLE orders (id BIGINT AUTO_INCREMENT PRIMARY KEY, order_number VARCHAR(30) NOT NULL UNIQUE, customer_id BIGINT NOT NULL,
  customer_name VARCHAR(120), customer_email VARCHAR(160), customer_phone VARCHAR(30),
  addr_recipient VARCHAR(120), addr_line1 VARCHAR(255), addr_city VARCHAR(80), addr_phone VARCHAR(30),
  subtotal DECIMAL(12,2) NOT NULL, discount DECIMAL(12,2) NOT NULL, shipping DECIMAL(12,2) NOT NULL, total DECIMAL(12,2) NOT NULL,
  coupon_code VARCHAR(40) NULL, payment_method VARCHAR(20) NOT NULL, status VARCHAR(20) NOT NULL, idempotency_key VARCHAR(80) NOT NULL,
  created_at TIMESTAMP(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
  UNIQUE KEY uq_order_idem (customer_id, idempotency_key), INDEX ix_order_customer (customer_id, created_at), INDEX ix_order_status (status),
  CONSTRAINT fk_order_user FOREIGN KEY (customer_id) REFERENCES users(id));
CREATE TABLE order_items (id BIGINT AUTO_INCREMENT PRIMARY KEY, order_id BIGINT NOT NULL, variant_id BIGINT NOT NULL, product_id BIGINT NOT NULL,
  product_name VARCHAR(160) NOT NULL, sku VARCHAR(60) NOT NULL, ml INT NOT NULL, unit_price DECIMAL(12,2) NOT NULL, quantity INT NOT NULL,
  CONSTRAINT ck_oi_qty CHECK (quantity > 0), CONSTRAINT fk_oi_order FOREIGN KEY (order_id) REFERENCES orders(id) ON DELETE CASCADE);
CREATE TABLE order_status_history (id BIGINT AUTO_INCREMENT PRIMARY KEY, order_id BIGINT NOT NULL, status VARCHAR(20) NOT NULL, actor VARCHAR(60) NOT NULL,
  changed_at TIMESTAMP(3) NOT NULL, INDEX ix_osh_order (order_id), CONSTRAINT fk_osh_order FOREIGN KEY (order_id) REFERENCES orders(id) ON DELETE CASCADE);
CREATE TABLE payments (payment_id VARCHAR(40) PRIMARY KEY, order_number VARCHAR(30) NOT NULL UNIQUE, method VARCHAR(20) NOT NULL, amount DECIMAL(12,2) NOT NULL,
  status VARCHAR(20) NOT NULL, reference VARCHAR(80) NOT NULL, demo BOOLEAN NOT NULL, receipt_label VARCHAR(160) NOT NULL, created_at TIMESTAMP(3) NOT NULL,
  CONSTRAINT fk_pay_order FOREIGN KEY (order_number) REFERENCES orders(order_number));
