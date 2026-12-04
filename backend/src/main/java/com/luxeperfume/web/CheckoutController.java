package com.luxeperfume.web;

import com.luxeperfume.application.checkout.*;
import com.luxeperfume.domain.checkout.CheckoutTotals;
import com.luxeperfume.web.Dtos.*;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

@RestController
public class CheckoutController {
    private final CheckoutService checkout; private final CurrentUserProvider user;
    public CheckoutController(CheckoutService checkout, CurrentUserProvider user) { this.checkout = checkout; this.user = user; }
    /** Server-side price preview. Totals are recomputed again at order time. */
    @PostMapping("/api/v1/checkout/preview")
    public M3Response<CheckoutTotals> preview(@RequestBody CheckoutPreview b) { return M3Response.ok("Checkout calculated", checkout.price(user.customerId(), b.couponCode()).totals()); }
    @PostMapping("/api/v1/checkout/validate")
    public M3Response<CheckoutTotals> validateCheckout(@RequestBody CheckoutPreview b) { return M3Response.ok("Checkout validated", checkout.price(user.customerId(), b.couponCode()).totals()); }
    @PostMapping("/api/v1/coupons/validate")
    public M3Response<CheckoutTotals> validate(@Valid @RequestBody CouponValidate b) { return M3Response.ok("Coupon valid", checkout.price(user.customerId(), b.code()).totals()); }
}
