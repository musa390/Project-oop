package com.luxeperfume.domain.inventory;
import java.time.Instant;
/** Inventory history row: tracks the AVAILABLE quantity before/after each change. */
public record StockMovement(long variantId, int previousQty, int changedQty, int newQty,
                            String reason, String orderRef, String actor, Instant at) {}
