# LUXE PERFUME — Full-Stack Beta

This package combines the supplied Customer Frontend, Admin Frontend, Spring Boot backend and MySQL database migrations.

## What is connected in this beta

- **One shared product catalogue:** the 12 catalogue records supplied inside the Customer Frontend ZIP are imported by Flyway into MySQL. The Customer Frontend no longer reads a hard-coded product array; it fetches active products from the backend.
- **Admin product management:** Admin product list, create, edit, archive and image upload use the backend API. Product and variant changes are stored in MySQL. Image files are stored in a Docker volume and served through the frontend proxy.
- **Inventory:** Admin stock adjustments update the MySQL inventory table and record a stock movement.
- **Admin authentication:** the first Admin is created from `APP_ADMIN_EMAIL` and `APP_ADMIN_PASSWORD`. No default password is included. Admin routes are protected by backend role checks.
- **SEO sitemap:** `/sitemap.xml` includes the public pages and live product URLs. Set `NEXT_PUBLIC_SITE_URL` to the canonical customer-site URL; Docker Compose defaults it to `http://localhost:3000`.
- **Customer accounts:** customer registration/sign-in uses the backend. Signed-in carts and wishlists are synchronized with MySQL. Guest cart/wishlist data is merged when the customer signs in.
- **Orders and checkout:** signed-in customer checkout uses server-calculated totals, coupon validation and an idempotency key. Orders, order items, payment demo records, coupon redemptions and order status history are stored in MySQL. Admin order status updates use the backend.
- **Persistence:** cart, wishlist, inventory, order, payment and coupon runtime adapters now use JDBC/MySQL rather than process-local in-memory stores.
- **Customer design:** existing Customer Frontend styling, theme, layout and visual design files were not intentionally redesigned. Changes are in the data/API and account/checkout behavior.

## Important source-data note

The initial 12 products and their descriptions, image URLs, prices and starting stock quantities were imported from the Customer Frontend ZIP you supplied. The ZIP did not contain a separate verified supplier catalogue or confirmed warehouse stock sheet. Review the initial prices and stock quantities in Admin before accepting real orders. Initial review counts/ratings were reset to zero because the supplied review content was illustrative, not verified customer feedback.

## Not connected / not production-ready yet

- bKash and Nagad are **demo payment adapters** only. They do not collect money. Cash on Delivery is available as an order method.
- Courier/shipping provider tracking is not connected. The tracking page shows the store's saved order-status history only.
- Verified customer reviews/ratings are not connected.
- Newsletter/contact email delivery remains in the supplied demo mode until a real email provider and verified sender are configured.
- Some Admin sections outside Products, Inventory and Orders (for example, customer CRM, newsletter, banners, staff and settings) remain preview-only and are not presented as database-backed features.
- The complete Docker build, Maven/JUnit suite, npm typecheck/lint and browser end-to-end checks could not be run in this build environment because package registry access, Maven and Docker executables were unavailable. Run the checks on the target computer before production use. Source-level TypeScript/TSX syntax validation completed without syntax diagnostics, and the pure domain classes plus JDBC adapter compiled with lightweight framework stubs.

## Requirements

- Docker Desktop with Docker Compose v2
- Internet access on first build so Docker can download base images and npm/Maven dependencies
- Windows PowerShell, macOS Terminal or Linux shell

## First-time setup (PowerShell)

1. Extract this folder to a path such as `D:\LUXE-PERFUME\LUXE-PERFUME-FULL-STACK`.
2. Open PowerShell in that folder.
3. Create your local environment file:

   ```powershell
   Copy-Item .env.example .env
   notepad .env
   ```

4. Replace every `CHANGE_ME` value in `.env`:
   - `DB_PASSWORD`: a strong MySQL application password
   - `DB_ROOT_PASSWORD`: a separate strong MySQL root password
   - `JWT_SECRET`: a random secret of at least 32 characters
   - `APP_ADMIN_EMAIL`: the email you will use to sign in to Admin
   - `APP_ADMIN_PASSWORD`: your own password, at least 12 characters
   - `SMTP_HOST`, `SMTP_USERNAME`, `SMTP_PASSWORD`, `CONTACT_FROM_EMAIL` and `CONTACT_TO_EMAIL`: your SMTP mailbox, verified sender and support inbox

   Keep `.env` private. Do not upload it or share its contents.

5. Validate the Compose file and start the stack:

   ```powershell
   docker compose config
   docker compose up -d --build
   docker compose ps
   ```

6. Open:
   - Customer site: http://localhost:3000
   - Admin dashboard: http://localhost:3001/login
   - Backend health: http://localhost:8080/actuator/health

   Sign in to Admin using the email/password you entered in `.env`.

Flyway applies the database migrations automatically on backend startup. The 12 supplied catalogue products are seeded once into the new database volume.

The customer contact form sends through the backend SMTP configuration and saves each submission in the Admin contact inbox. Configure valid SMTP credentials and a sender address authorized by your provider; secrets belong only in `.env` or your deployment secret store. Store Settings controls contact details, display-only currency labels, shipping thresholds and tax. Checkout prices remain stored in BDT, and Cash on Delivery is the only enabled payment method.

## Existing Docker stack and existing database safety

This Compose project is intentionally named `luxe-perfume` and creates its own named MySQL volume. It does **not** delete or overwrite a volume from your previous project. Your earlier MySQL data remains in its existing Docker volume.

The default ports (3000, 3001, 3307 and 8080) may already be occupied by the previous running containers. If they are, first open PowerShell in the *old* project directory and run:

```powershell
docker compose stop
```

This stops the old containers but does not delete their volumes or database data. Then start this package. To resume the old stack later, use `docker compose start` from its directory.

**Never run `docker compose down -v`, `docker volume rm`, Docker Desktop Clean/Purge Data or a factory reset** if you need to preserve existing database data. The new stack's MySQL data is kept in its `mysql_data` volume. `docker compose down` without `-v` removes containers but keeps named volumes.

## Useful commands

```powershell
# Check service health/status
docker compose ps

# Follow backend logs (Flyway, API, authentication)
docker compose logs -f backend

# Follow all service logs
docker compose logs -f

# Restart only the Admin frontend after an Admin code change
docker compose up -d --build --no-deps admin-frontend

# Stop this stack but keep database and uploaded images
docker compose down
```

## Vercel deployment note

Vercel can host the Customer and Admin Next.js frontends, but it does not host this Spring Boot/MySQL Docker stack. Deploy the backend and MySQL on a service that supports containers and persistent storage, then set `NEXT_PUBLIC_API_BASE_URL` on each Vercel project to the HTTPS backend URL plus `/api/v1`.

For the hosted backend set `APP_COOKIE_SECURE=true` and `APP_CORS_ALLOWED_ORIGINS` to the exact HTTPS Customer and Admin origins (comma-separated). The backend then uses cross-site-compatible `SameSite=None; Secure` auth cookies. Do not upload `.env`, database passwords, JWT secrets or uploaded-image volumes to GitHub.

## API and data flow

```text
Admin browser ─────┐
                   ├── http://localhost:8080/api/v1 ── Spring Boot ── MySQL
Customer browser ──┘                                  │
                                                      └── /uploads (persistent Docker volume)
```

- Browser-facing API base URL is `http://localhost:8080/api/v1`.
- Backend-to-MySQL traffic uses Compose DNS `mysql:3306`.
- Uploaded images are saved under `/app/uploads` in the persistent `product_uploads` volume.
- Customer and Admin frontends proxy `/uploads/*` to the backend service internally.

## Product workflow

1. Sign in to Admin.
2. Open Products.
3. Add or edit a product; upload a JPG, PNG or WebP image (maximum 1.5 MB).
4. Save. The backend writes the product, variants, image URLs and stock to MySQL.
5. Refresh the Customer site. Active products are fetched from the same API/database.
6. Archive a product to remove it from the public catalogue without deleting historical inventory/order references.

## Local development without Docker

- Backend: run the Spring Boot application with MySQL and the environment variables from `.env`.
- Customer Frontend: `npm ci`, then `npm run dev` (port 3000).
- Admin Frontend: `npm ci`, then `npm run dev` (port 3000; set `NEXT_PUBLIC_API_BASE_URL=http://localhost:8080/api/v1` and `NEXT_PUBLIC_APP_MODE=live`).

The Docker Compose setup is the recommended beta path because it configures the backend service URL, database networking, image volume and build-time public API URL together.


## Live synchronization

Customer catalogue and Admin order/payment data refresh every 15 seconds and when the browser tab regains focus. Product create/edit/archive and order/payment records use the shared backend database.
