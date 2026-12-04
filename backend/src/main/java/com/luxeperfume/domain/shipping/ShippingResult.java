package com.luxeperfume.domain.shipping;
import com.luxeperfume.domain.common.Money;
public record ShippingResult(Money charge, String label) {}
