# Payment Demo Flow
No real gateway, no API key, no merchant call anywhere in the code.
1. Customer picks bkash / nagad / cod in checkout.
2. `PaymentMethodRegistry.get(code)` returns the matching `PaymentMethod` (polymorphism).
3. bKash/Nagad -> `DEMO_CONFIRMED`, `demo=true`, receipt "DEMO PAYMENT (…) - no real money was charged". Reference `DEMO-BKASH-<orderNumber>`.
4. COD -> `COD_PENDING`, receipt "payable when the order is delivered". Never shown as collected.
5. Cancel -> payment `CANCELLED`.
`PaymentResult.realMoneyCharged()` is hard-wired `false`.
Note: the allowed statuses are exactly PENDING, DEMO_CONFIRMED, COD_PENDING, CANCELLED, so there is no "COD collected" state after delivery. Add one only if the owner wants it.
