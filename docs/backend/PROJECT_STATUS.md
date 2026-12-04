# Updated project status

The full-stack beta now includes the JDBC adapters and product/catalogue integration described in the root `INTEGRATION_STATUS.md`.

Runtime adapters are configured through `JdbcPersistenceAdapters` for carts, wishlists, catalogue lookups, inventory, orders, payments and coupons. The original `InMemoryStores` remains in source only for isolated domain tests and is not wired as a runtime Spring bean.

See the root `README.md` for setup, known limitations and verification status. Docker/Maven/npm builds still require verification on the target computer.
