package com.luxeperfume.domain.order;
import java.time.Instant;
public record StatusChange(OrderStatus status, String actor, Instant at) {}
