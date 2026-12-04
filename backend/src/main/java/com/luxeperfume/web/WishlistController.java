package com.luxeperfume.web;

import com.luxeperfume.application.wishlist.WishlistService;
import com.luxeperfume.web.Dtos.WishlistAdd;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.web.bind.annotation.*;

@org.springframework.transaction.annotation.Transactional
@RestController @RequestMapping("/api/v1/wishlist")
public class WishlistController {
    private final WishlistService wl; private final CurrentUserProvider user;
    public WishlistController(WishlistService wl, CurrentUserProvider user) { this.wl = wl; this.user = user; }
    @GetMapping public M3Response<List<Long>> get() { return M3Response.ok("Wishlist retrieved", wl.view(user.customerId())); }
    @PostMapping("/items") public M3Response<List<Long>> add(@Valid @RequestBody WishlistAdd b) { return M3Response.ok("Added", wl.add(user.customerId(), b.productId())); }
    @DeleteMapping("/items/{productId}") public M3Response<List<Long>> remove(@PathVariable long productId) { return M3Response.ok("Removed", wl.remove(user.customerId(), productId)); }
}
