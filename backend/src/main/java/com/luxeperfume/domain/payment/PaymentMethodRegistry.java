package com.luxeperfume.domain.payment;
import java.util.*;

/** [POL] Selects the implementation by code. No if/else chain. */
public class PaymentMethodRegistry {
    private final Map<String, PaymentMethod> methods = new HashMap<>();
    public PaymentMethodRegistry(Collection<? extends PaymentMethod> all) {
        for (PaymentMethod m : all) methods.put(m.code(), m);
    }
    public PaymentMethod get(String code) {
        PaymentMethod m = code == null ? null : methods.get(code.toLowerCase());
        if (m == null) throw new IllegalArgumentException("Unsupported payment method: " + code);
        return m;
    }
}
