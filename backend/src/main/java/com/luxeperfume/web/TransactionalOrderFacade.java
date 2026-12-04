package com.luxeperfume.web;

import com.luxeperfume.application.order.*;
import com.luxeperfume.domain.order.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** ONE database transaction per operation: order + stock + coupon + payment + cart commit together or roll back together. */
@Service
public class TransactionalOrderFacade {
    private final OrderService orders;
    public TransactionalOrderFacade(OrderService orders) { this.orders = orders; }
    @Transactional public Order place(PlaceOrderCommand c) { return orders.place(c); }
    @Transactional public Order cancel(long customerId, String number) { return orders.cancelByCustomer(customerId, number); }
    @Transactional public Order adminStatus(String number, OrderStatus s, String actor) { return orders.adminUpdateStatus(number, s, actor); }
}
