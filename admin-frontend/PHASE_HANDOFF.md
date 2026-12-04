# LUXE PERFUME Admin — Phase Handoff

## Implemented in this source package
- Admin dashboard shell and module navigation from prior phases.
- Dedicated login form UI; mock mode deliberately refuses fake sign-in.
- Typed product variant, order detail/timeline, stock movement, coupon, role and permission domain models.
- Central API client with credentials included, normalized network/HTTP errors, 401 session-expired and 403 access-denied events.
- Explicit mock/live mode boundary; live failures never silently fall back to mock data.
- Service layer for authentication, products, orders, customers, inventory, banners, newsletter, contact messages, staff, categories, brands and settings.
- Coupon eligibility calculation, order status transition rules, and role permission map.
- Automated static contract checks in `tests/domain.test.mjs`.

## Not verifiable / blocked on external team inputs
- Real backend endpoints and Member 4 OpenAPI contract were not supplied. Real login/session, server authorization, API data persistence, upload, mail/newsletter, audit logs and secure settings cannot be claimed complete.
- Customer website source/catalog ZIP was not present in the working directory; sample fragrance records remain illustrative.
- npm dependencies were not installed in this environment, so TypeScript, ESLint and Next production build have not been run.

## Commands
`npm install`, `npm run test`, `npm run typecheck`, `npm run lint`, `npm run build`, `npm run dev`.

## Release gate
Set `NEXT_PUBLIC_APP_MODE=live` only after reconciling `docs/API_CONTRACT_REQUIRED.md` with the actual backend OpenAPI spec and passing integration/security tests. This package is not production-verified yet.
