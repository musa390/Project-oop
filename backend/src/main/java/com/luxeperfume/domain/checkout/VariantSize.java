package com.luxeperfume.domain.checkout;
/** Existing customer pricing: 30ml=58%, 50ml=78%, 100ml=100% of base price (verify against ZIP when available). */
public enum VariantSize {
    ML30(30, 58), ML50(50, 78), ML100(100, 100);
    private final int ml; private final int percentOfBase;
    VariantSize(int ml, int p) { this.ml = ml; this.percentOfBase = p; }
    public int ml() { return ml; }
    public int percentOfBase() { return percentOfBase; }
}
