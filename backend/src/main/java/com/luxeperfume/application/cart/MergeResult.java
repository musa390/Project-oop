package com.luxeperfume.application.cart;
import java.util.List;
/** merged: variantIds added/capped; skipped: variantIds that could not be merged (reason in parallel list). */
public record MergeResult(CartView cart, List<Long> adjusted, List<Long> skipped) {}
