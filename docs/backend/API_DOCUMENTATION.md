# API Documentation

The versioned contract is [api/openapi.yaml](../api/openapi.yaml). The implemented Member 3 routes are documented in [customer-api.md](../api/customer-api.md) and [admin-api.md](../api/admin-api.md).

All prices, discounts, delivery charges, stock, and order transitions are server-authoritative. Clients must send `Idempotency-Key` for order creation and must not calculate final totals as trusted values.
