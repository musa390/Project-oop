package com.luxeperfume.domain.inventory;
public class InsufficientStockException extends RuntimeException {
    public InsufficientStockException(String m) { super(m); }
}
