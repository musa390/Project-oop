package com.luxeperfume.application.port;
import com.luxeperfume.domain.order.Order;
import java.util.*;
public interface OrderRepository {
    String nextOrderNumber();
    Optional<Order> findByIdempotencyKey(long customerId, String key);
    /** Atomic. Returns the stored order: the given one, or the existing one if the key was already used.
     *  DB adapter: UNIQUE(customer_id, idempotency_key) and catch the duplicate-key error. */
    Order saveIfKeyAbsent(Order order);
    void save(Order order);
    Optional<Order> findByNumber(String orderNumber);
    List<Order> findByCustomer(long customerId);
    List<Order> findAll();
    /** Compensation only (in a DB the surrounding transaction rollback does this). */
    void remove(String orderNumber);
}
