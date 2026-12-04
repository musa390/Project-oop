# LUXE PERFUME — Admin Frontend

Next.js 15 / React 19 / TypeScript admin workspace for Member 1.

## Run locally
```bash
npm install
cp .env.example .env.local
npm run dev
```
Open http://localhost:3001.

## Scripts
- `npm run dev` — local development server
- `npm run test` — Node test runner static contract checks
- `npm run typecheck` — TypeScript validation
- `npm run lint` — ESLint
- `npm run build` — production build
- `npm run start` — production server

## Modes
`NEXT_PUBLIC_APP_MODE=mock` is the explicit development default. Existing dashboard sample records are illustrative and browser-local. The centralized service layer is prepared for `live`, uses `credentials: include`, normalizes 401/403/network errors, and intentionally does not silently fall back to mock data. Mock mode login is disabled; it does not create a fake authenticated session.

## Domain foundations
Product variants (30/50/100ml), detailed order/timeline, stock movements, coupon validation, order state transitions, and role permission maps are defined under `src/types` and `src/lib/domain`. API services are in `src/lib/api/services`.

## Backend integration gate
The backend and OpenAPI contract from Members 2 and 4 were not included in the supplied files. See `docs/API_CONTRACT_REQUIRED.md`. Do not enable live mode until endpoint schemas, cookie auth, server-side authorization, upload handling, and integration tests are confirmed.

## Verification status
Run `npm install && npm run test && npm run typecheck && npm run lint && npm run build`. A generated package must not be labelled production verified until all commands pass and live backend integration is tested.
