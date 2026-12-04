# Business Rules (Member 3)
| Rule | Value | Source | Where enforced |
|---|---|---|---|
| Variant price | 30ml=58%, 50ml=78%, 100ml=100% of base, whole taka HALF_UP | Master prompt; **rounding unverified vs ZIP** | `domain/checkout/PriceCalculator` |
| Coupons | LUXE10=10%, WELCOME5=5%, max discount ৳1,000 | Master prompt | `domain/coupon/CouponDefaults` |
| Coupon checks | active, expiry, usage limit, min order, per-customer limit | Member 3 prompt | `domain/coupon/Coupon.evaluate` |
| Delivery | ৳120 below ৳8,000, free at/above; config `luxe.shipping.*` | Master prompt; **uses pre-discount subtotal (assumed)** | `domain/shipping/ShippingPolicy` |
| Money | BigDecimal only | Member 3 prompt | `domain/common/Money` |
| Prices | always read from DB catalog, never from request | Member 3 prompt | `application/checkout/CheckoutService`, `PlaceOrder` DTO has no price fields |
| Order snapshot | name, SKU, ml, unit price, qty, customer, address copied at order time | Member 3 prompt | `domain/order/OrderItem`, `Order` |
| Idempotency | `Idempotency-Key` header; UNIQUE(customer_id, key); retry returns same order | Member 3 prompt | `OrderRepository.saveIfKeyAbsent` |
| Order after payment | DEMO_CONFIRMED -> CONFIRMED; COD -> PENDING until admin confirms | **My assumption** | `OrderService.place` |
