package com.shopsphere.controller;

import com.shopsphere.dto.CartResponse;
import com.shopsphere.entity.CartItem;
import com.shopsphere.service.CartService;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.validation.annotation.Validated;

import jakarta.validation.constraints.NotNull;

import java.util.List;

@Validated
@RestController
@RequestMapping("/api/cart")
public class CartController {

    private final CartService cartService;

    public CartController(CartService cartService) {
        this.cartService = cartService;
    }

    @PostMapping("/{productId}")
    public ResponseEntity<CartItem> addProductToCart(
            Authentication authentication,
            @PathVariable Long productId) {

        return ResponseEntity.ok(
                cartService.addProductToCart(
                        authentication.getName(), productId));
    }

    @GetMapping
    public ResponseEntity<List<CartItem>> getMyCart(
            Authentication authentication) {

        return ResponseEntity.ok(
                cartService.getMyCart(authentication.getName()));
    }

    @PostMapping("/bulk")
    public ResponseEntity<List<CartItem>> addMultipleProducts(
            Authentication authentication,
            @RequestBody List<Long> productIds) {

        return ResponseEntity.ok(
                cartService.addMultipleProducts(
                        authentication.getName(), productIds));
    }

    @PutMapping("/{productId}")
    public ResponseEntity<CartItem> updateQuantity(
            Authentication authentication,
            @PathVariable Long productId,
            @RequestParam @NotNull(message = "Quantity cannot be null") Integer quantity) {

        return ResponseEntity.ok(
                cartService.updateQuantity(
                        authentication.getName(),
                        productId,
                        quantity));
    }

    @DeleteMapping("/{productId}")
    public ResponseEntity<String> removeProductFromCart(
            Authentication authentication,
            @PathVariable Long productId) {

        cartService.removeProductFromCart(
                authentication.getName(), productId);

        return ResponseEntity.ok(
                "Product removed from cart successfully");
    }

    @GetMapping("/total")
    public ResponseEntity<CartResponse> getCartTotal(
            Authentication authentication) {

        return ResponseEntity.ok(
                cartService.getCartTotal(authentication.getName()));
    }

    @PostMapping("/move-from-wishlist/{productId}")
    public ResponseEntity<CartItem> moveWishlistProductToCart(
            Authentication authentication,
            @PathVariable Long productId) {

        return ResponseEntity.ok(
                cartService.moveWishlistProductToCart(
                        authentication.getName(), productId));
    }

    @DeleteMapping
    public ResponseEntity<String> clearCart(
            Authentication authentication) {

        cartService.clearCart(authentication.getName());

        return ResponseEntity.ok(
                "Cart cleared successfully");
    }
}
