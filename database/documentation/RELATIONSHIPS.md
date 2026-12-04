# Relationships

- A user owns addresses, one cart, one wishlist and many orders.
- A product belongs to a category, optionally a brand, and has many variants and images.
- A variant has exactly one inventory row.
- An order has many immutable item snapshots and status-history rows.
- A coupon has many redemption records; `(coupon_code, order_number)` is unique.
- Customer, admin and staff access is represented by role join tables.
