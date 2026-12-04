package com.luxeperfume.web;
import jakarta.validation.constraints.*;
public final class Dtos {
    private Dtos() {}
    public record AddCartItem(@Positive long variantId, @Positive int quantity) {}
    public record UpdateCartItem(@Positive int quantity) {}
    public record GuestLineDto(@Positive long variantId, @Positive int quantity) {}
    public record MergeCart(@NotNull java.util.List<GuestLineDto> items) {}
    public record WishlistAdd(@Positive long productId) {}
    public record CheckoutPreview(String couponCode) {}
    public record CouponValidate(@NotBlank String code) {}
    public record AddressDto(@NotBlank String recipient, @NotBlank String line1, @NotBlank String city, @NotBlank String phone) {}
    public record PlaceOrder(@NotNull @jakarta.validation.Valid AddressDto address, String couponCode, @NotBlank String paymentMethod) {}   // NO price/total fields on purpose
    public record AdminStatus(@NotNull com.luxeperfume.domain.order.OrderStatus status) {}
    public record InventoryAdjust(int delta, @NotBlank String reason) {}
}
