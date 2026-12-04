package com.luxeperfume.web;

import com.luxeperfume.application.inventory.InventoryService;
import com.luxeperfume.application.order.OrderService;
import com.luxeperfume.domain.inventory.*;
import com.luxeperfume.domain.order.Order;
import com.luxeperfume.domain.payment.PaymentRecord;
import com.luxeperfume.web.Dtos.*;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

/** Role check is enforced server-side. Member 2 defines the exact authority names; ADMIN/STAFF assumed here. */
@RestController @RequestMapping("/api/v1/admin")
@org.springframework.transaction.annotation.Transactional
@PreAuthorize("hasAnyRole('ADMIN','STAFF')")
public class AdminController {
    private final OrderService orders; private final TransactionalOrderFacade facade; private final InventoryService inv; private final CurrentUserProvider user;
    public AdminController(OrderService o, TransactionalOrderFacade f, InventoryService i, CurrentUserProvider u) { orders = o; facade = f; inv = i; user = u; }
    @GetMapping("/orders") public M3Response<List<Order>> orders() { return M3Response.ok("Orders retrieved", orders.listAll()); }
    @PatchMapping("/orders/{number}/status") public M3Response<Order> status(@PathVariable String number, @Valid @RequestBody AdminStatus b) { return M3Response.ok("Status updated", facade.adminStatus(number, b.status(), user.actor())); }
    @GetMapping("/inventory") public M3Response<List<Inventory>> inventory() { return M3Response.ok("Inventory retrieved", inv.all()); }
    @GetMapping("/inventory/low-stock") public M3Response<List<Inventory>> low() { return M3Response.ok("Low stock retrieved", inv.lowStock()); }
    @GetMapping("/inventory/{variantId}/history") public M3Response<List<StockMovement>> history(@PathVariable long variantId) { return M3Response.ok("History retrieved", inv.history(variantId)); }
    @PatchMapping("/inventory/{variantId}") public M3Response<Inventory> adjust(@PathVariable long variantId, @Valid @RequestBody InventoryAdjust b) { return M3Response.ok("Stock adjusted", inv.adjust(variantId, b.delta(), b.reason(), user.actor())); }
    @GetMapping("/payments") public M3Response<List<PaymentRecord>> payments() { return M3Response.ok("Demo payments retrieved", orders.listPayments()); }
}
