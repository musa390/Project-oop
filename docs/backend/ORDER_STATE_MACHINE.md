# Order State Machine (`domain/order/OrderStatus`)
```
PENDING -> CONFIRMED -> PROCESSING -> SHIPPED -> OUT_FOR_DELIVERY -> DELIVERED
   \          \            \
    +----------+------------+--> CANCELLED   (only before SHIPPED; DELIVERED/CANCELLED are terminal)
```
Anything else throws `IllegalStateException`, surfaced as `INVALID_TRANSITION` (HTTP 409). "Cancel only before SHIPPED" is my assumption: confirm with the owner.
Stock side effects: SHIPPED commits reserved->sold. CANCELLED releases reserved, cancels payment, undoes coupon redemption.
