# Inventory Rules
- Per variant: available, reserved, sold, low-stock threshold. History row for every change (previous, changed, new, reason, order, actor, time).
- Lifecycle: order placed -> reserve (available-, reserved+); SHIPPED -> commit (reserved-, sold+); cancel before ship -> release; admin adjust cannot go negative.
- Concurrency strategy and why: `Inventory` methods are `synchronized` (proven by the 50-buyer and 10-customer tests) but that only protects ONE JVM. In MySQL the JPA adapter must load the row with `PESSIMISTIC_WRITE` inside the order transaction (simple, correct for a hot last-unit race; optimistic locking would cause retry storms). `version` column and `CHECK (>= 0)` are the safety net. Reservations are taken in ascending variantId order to avoid deadlocks.
