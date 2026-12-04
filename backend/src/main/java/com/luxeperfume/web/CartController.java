package com.luxeperfume.web;

import com.luxeperfume.application.cart.*;
import com.luxeperfume.web.Dtos.*;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

@org.springframework.transaction.annotation.Transactional
@RestController @RequestMapping("/api/v1/cart")
public class CartController {
    private final CartService cart; private final CurrentUserProvider user;
    public CartController(CartService cart, CurrentUserProvider user) { this.cart = cart; this.user = user; }
    @GetMapping public M3Response<CartView> get() { return M3Response.ok("Cart retrieved", cart.view(user.customerId())); }
    @PostMapping("/items") public M3Response<CartView> add(@Valid @RequestBody AddCartItem b) { return M3Response.ok("Item added", cart.add(user.customerId(), b.variantId(), b.quantity())); }
    @PatchMapping("/items/{variantId}") public M3Response<CartView> update(@PathVariable long variantId, @Valid @RequestBody UpdateCartItem b) { return M3Response.ok("Item updated", cart.update(user.customerId(), variantId, b.quantity())); }
    @DeleteMapping("/items/{variantId}") public M3Response<CartView> remove(@PathVariable long variantId) { return M3Response.ok("Item removed", cart.remove(user.customerId(), variantId)); }
    @DeleteMapping public M3Response<CartView> clear() { return M3Response.ok("Cart cleared", cart.clear(user.customerId())); }
    @PostMapping("/merge") public M3Response<MergeResult> merge(@Valid @RequestBody MergeCart b) {
        return M3Response.ok("Cart merged", cart.merge(user.customerId(), b.items().stream().map(i -> new GuestLine(i.variantId(), i.quantity())).toList()));
    }
}
