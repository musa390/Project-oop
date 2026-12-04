# Admin API integration status

The following Admin features are wired to the supplied backend contract in this beta:

- `GET /api/v1/auth/me`, `POST /api/v1/auth/login`, `POST /api/v1/auth/logout`, `POST /api/v1/auth/refresh`
- `GET /api/v1/products`, `GET /api/v1/products/{id}`, `POST /api/v1/products`, `PUT /api/v1/products/{id}`, `DELETE /api/v1/products/{id}` (soft archive)
- `POST /api/v1/admin/uploads` (JPG/PNG/WebP, max 1.5 MB)
- `GET /api/v1/admin/inventory`, `PATCH /api/v1/admin/inventory/{variantId}`
- `GET /api/v1/admin/orders`, `PATCH /api/v1/admin/orders/{number}/status`

The Admin dashboard uses cookie authentication and CSRF tokens. Product, inventory and order changes are persisted by the backend. Admin sections for CRM, banners, newsletter, staff and other content/settings remain preview-only; do not treat those preview sections as persistent/live features.

See root `README.md` and `INTEGRATION_STATUS.md` for setup and verification limitations.
