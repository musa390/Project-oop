# Project Master Plan

1. Freeze the API contract against the actual frontend requests.
2. Apply Flyway migrations to a disposable MySQL instance.
3. Implement JPA adapters for the existing application ports.
4. Add Member 2 authentication/catalog endpoints.
5. Add the two frontend modules and migrate local storage safely.
6. Run customer, admin, cross-system, visual, and security tests.
7. Build the complete Docker stack and deploy only after health verification.
