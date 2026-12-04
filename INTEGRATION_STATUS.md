# Integration status and verification notes

## Implemented in source

- Imported the 12 supplied storefront products into Flyway migration `V13__seed_customer_catalog.sql`.
- Added product metadata migration `V12__extend_product_storefront_fields.sql`.
- Added product DTO/controller endpoints for list, detail, create, update and soft archive.
- Added protected product image upload endpoint and persistent upload directory.
- Added initial Admin account bootstrap from environment variables.
- Added CSRF-aware cookie API clients for Admin and Customer frontends.
- Replaced Customer hard-coded product list with runtime API loading; the Customer product/theme styling was retained.
- Connected customer sign-in/registration, cart/wishlist sync, checkout preview, coupon validation, order placement, order history and account-scoped order lookup to backend endpoints.
- Added JDBC/MySQL adapters for cart, wishlist, catalogue lookup, inventory, orders, payments and coupons; removed runtime wiring to `InMemoryStores`.
- Connected Admin products, inventory adjustments and order status updates to backend APIs.
- Added Compose services, health checks, named database/image volumes, Dockerfiles and environment examples.

## Verification status

- TypeScript/TSX transpile syntax check: **0 syntax diagnostics** at last run.
- Java domain classes and `JdbcPersistenceAdapters`: **javac compile pass** with lightweight Jackson/Spring API stubs (not a substitute for the full Maven/Spring build).
- Full TypeScript typecheck / ESLint / Next production build: **not run** (npm registry access unavailable in this environment).
- Maven compile / JUnit tests: **not run** (Maven/JDK executables unavailable in this environment).
- Docker Compose build / container smoke test: **not run** (Docker executable unavailable in this environment).
- MySQL Flyway migration execution and real browser checkout: **not run**.

This package is therefore an integration beta source package, not a production-certified release. Run the Docker build and end-to-end checks on the target machine before taking real orders. Do not enable real payment processing; only demo payment methods are present.

## Follow-up synchronization fixes

- Customer catalogue now refreshes on a 15-second interval and browser focus/visibility changes. A temporary network error no longer clears the last successfully loaded catalogue.
- Admin Dashboard refreshes products, orders and payment records on a 15-second interval and browser focus/visibility changes.
- Admin Payments view now reads persisted records from `GET /api/v1/admin/payments` rather than presenting only local preview rows.
- Customer storefront visual styling and layout files were not changed.

## Validation performed for this handoff

- All 51 TypeScript/TSX source files passed TypeScript transpile syntax diagnostics.
- `docker-compose.yml` parsed as valid YAML and contains MySQL, backend, customer frontend and admin frontend services.
- Full `npm ci`, Next.js typecheck/production builds, Maven tests, Docker image builds, MySQL migration execution and browser checkout were not run here: dependency registry access was unavailable, and Docker/Maven executables are not installed in this environment.
- Payment provider limitation remains: bKash/Nagad are demo adapters, not live payment gateways. Real collection requires the store's merchant credentials and verified provider webhook setup.

## Docker verification on the target machine (2026-12-03)

- Backend, MySQL, Customer Frontend and Admin Frontend containers started successfully with Docker Compose.
- Backend production Maven build passed inside the Docker image.
- Customer Frontend production Next.js build passed; Admin Frontend production build passed.
- Public health/catalogue/category/brand/collection API smoke checks returned HTTP 200.
- Fixed JDBC cart hydration so persisted `cart_items` are returned to checkout instead of appearing empty.
- Fixed customer auth/cart synchronization so a wishlist sync failure cannot discard a valid login session.
- Completed a real customer login → cart → COD checkout → order-success flow. The order was persisted as `PENDING`, and inventory reservation was reflected in MySQL.
- Added production cookie behavior: `APP_COOKIE_SECURE=true` uses `SameSite=None; Secure` for a separately hosted Vercel frontend and API.
- Remaining launch requirements: deploy the Spring Boot/MySQL backend on a persistent container host, configure HTTPS CORS origins and secrets, and connect real bKash/Nagad/courier/email services if those features are required.
