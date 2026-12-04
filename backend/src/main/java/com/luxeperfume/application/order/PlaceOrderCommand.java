package com.luxeperfume.application.order;
import com.luxeperfume.domain.order.*;
public record PlaceOrderCommand(long customerId, CustomerSnapshot customer, AddressSnapshot address,
                                String couponCode, String paymentMethodCode, String idempotencyKey) {}
