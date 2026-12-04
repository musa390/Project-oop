# Member 3 - PHASE_HANDOFF
**Status: IN PROGRESS** (not VERIFIED COMPLETE)

## Verified here (javac + Java 21, run 5x, stable)
- `DomainSelfTest` 46/46, `ApplicationSelfTest` 63/63: cart, wishlist, checkout re-pricing, order placement, snapshot, idempotent retry, ownership, cancel + stock/coupon/payment restore, admin lifecycle, rollback on failure, 12-way duplicate-key race (1 order), 10-customer last-stock race (exactly 4 win, never negative).
- Compile command: `java -m jdk.compiler/com.sun.tools.javac.Main -d out $(find backend/src -name '*.java' -not -path '*/web/*' -not -path '*/junit/*')`
  then `java -cp out com.luxeperfume.domain.ApplicationSelfTest`

## Written but NOT compiled or run (no Spring/JUnit jars, no network)
`web/*` (controllers, DTOs, config, `TransactionalOrderFacade`, exception handler), `test/.../junit/OrderFlowJUnitTest.java`.

## Blocked / not done
1. JPA adapters for the `application/port/*` interfaces (need Member 4's final schema; proposal in `resources/db/migration-proposal/`).
2. `CatalogPort` adapter over Member 2's product/variant module; `CurrentUserProvider` implementation; Member 2's security authority names (`ADMIN`/`STAFF` assumed).
3. MySQL concurrency/locking tests, Testcontainers, `mvn test`, Docker, deployment.
4. Mockito tests; OpenAPI contract match (Member 4's contract not seen).
5. Git branch/commit/PR: no repository access here. Suggested: branch `feature/member-3-business-logic`, commit `feat(order): implement ecommerce business logic and demo payments`.

## Unverified assumptions (ZIP not provided)
58/78/100% + whole-taka rounding; delivery on pre-discount subtotal; coupons have no expiry/limit; cancel only before SHIPPED; demo-paid orders auto-CONFIRMED, COD stays PENDING.

## Next exact action
Share ZIP + Member 2 backend + Member 4 schema/openapi.yaml; then (1) check the assumptions above, (2) add JPA adapters, (3) compile `web/*`, run `mvn test`.
## Member 4 Integration Baseline

Status: **IN PROGRESS**. Member 4 added Flyway V1–V10, MySQL schema documentation, ERD, seed scaffolding, OpenAPI contract, Docker Compose, CI, and project status records. Full acceptance remains blocked because the Customer ZIP, Member 1 admin frontend, Member 2 backend, live MySQL, and deployment credentials are absent from this checkout. No deployment URL or Git commit hash is fabricated.
