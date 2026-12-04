package com.luxeperfume.web;

import com.luxeperfume.application.order.*;
import com.luxeperfume.domain.order.*;
import com.luxeperfume.web.Dtos.PlaceOrder;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.web.bind.annotation.*;

@RestController @RequestMapping("/api/v1/orders")
public class OrderController {
    private final TransactionalOrderFacade facade; private final OrderService orders; private final CurrentUserProvider user;
    public OrderController(TransactionalOrderFacade f, OrderService o, CurrentUserProvider u) { facade = f; orders = o; user = u; }

    @PostMapping
    public M3Response<Order> place(@RequestHeader("Idempotency-Key") String key, @Valid @RequestBody PlaceOrder b) {
        var a = b.address();
        return M3Response.ok("Order placed", facade.place(new PlaceOrderCommand(user.customerId(),
                new CustomerSnapshot(user.displayName(), user.email(), user.phone()),
                new AddressSnapshot(a.recipient(), a.line1(), a.city(), a.phone()), b.couponCode(), b.paymentMethod(), key)));
    }
    @GetMapping public M3Response<List<Order>> mine() { return M3Response.ok("Orders retrieved", orders.listForCustomer(user.customerId())); }
    @GetMapping("/{number}") public M3Response<Order> one(@PathVariable String number) { return M3Response.ok("Order retrieved", orders.get(user.customerId(), number)); }
    @GetMapping("/{number}/tracking") public M3Response<List<StatusChange>> track(@PathVariable String number) { return M3Response.ok("Tracking retrieved", orders.tracking(user.customerId(), number)); }
    @PostMapping("/{number}/cancel") public M3Response<Order> cancel(@PathVariable String number) { return M3Response.ok("Order cancelled", facade.cancel(user.customerId(), number)); }
}
