# Java OOP Implementation (Member 3)
| Pillar | Real files | How |
|---|---|---|
| [ENC] | `domain/common/Money`, `domain/inventory/Inventory`, `domain/coupon/Coupon`, `domain/cart/Cart`+`CartItem`, `domain/order/Order`, `domain/payment/PaymentRecord`, `domain/wishlist/Wishlist` | Private fields; stock, usage count, status and quantity change only through validating methods |
| [INH] | `domain/payment/BasePaymentMethod` -> `BkashDemoPayment`, `NagadDemoPayment`, `CashOnDeliveryPayment` | Shared validation + reference generation inherited; `process()` is a final template method. `BaseEntity`/`AuditableEntity` belong to Member 2 and are not duplicated |
| [ABS] | `PaymentMethod`, `DiscountStrategy`, `ShippingStrategy`, `NotificationService`, `EmailTransport`, and the `application/port/*` interfaces | Services depend on interfaces only |
| [POL] | `PaymentMethodRegistry`, `Coupon` (any `DiscountStrategy`), `ShippingPolicy` (Standard/Free), `EmailNotification` (transport or fallback), `LogNotification`/`NoOpNotification` | Implementation picked at runtime, no payment if/else chain |
