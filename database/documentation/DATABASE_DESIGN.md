# Database Design

The schema uses MySQL 8, InnoDB, foreign keys, unique business keys, decimal money columns, and Flyway versioning. Product variants are first-class records so 30ml, 50ml and 100ml inventory and prices remain independent.

## Ownership

| Area | Tables |
|---|---|
| Access | users, roles, permissions, user_roles, role_permissions, refresh_tokens |
| Catalog | products, categories, brands, collections, product_collections, product_images, product_variants |
| Shopping | carts, cart_items, wishlists, wishlist_items, addresses |
| Commerce | orders, order_items, order_status_history, payments, coupons, coupon_redemptions |
| Operations | inventory, inventory_movements, audit_logs |
| Content | reviews, banners, newsletter_subscribers, contact_messages |

Order rows contain customer, address and item snapshots; historical orders do not depend on later catalog edits.
