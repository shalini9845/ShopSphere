package com.shopsphere.controller;

import com.shopsphere.entity.WishlistItem;
import com.shopsphere.service.WishlistService;
import com.shopsphere.dto.WishlistStockResponse;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/wishlist")
public class WishlistController {

    private final WishlistService wishlistService;

    public WishlistController(WishlistService wishlistService) {
        this.wishlistService = wishlistService;
    }

    @PostMapping("/{productId}")
    public ResponseEntity<WishlistItem> addProduct(
            Authentication authentication,
            @PathVariable Long productId) {

        return ResponseEntity.ok(
                wishlistService.addProductToWishlist(
                        authentication.getName(), productId));
    }

    @PostMapping("/bulk")
    public ResponseEntity<List<WishlistItem>> addMultipleProducts(
            Authentication authentication,
            @RequestBody List<Long> productIds) {

        return ResponseEntity.ok(
                wishlistService.addMultipleProducts(
                        authentication.getName(), productIds));
    }

    @GetMapping
    public ResponseEntity<List<WishlistItem>> getMyWishlist(
            Authentication authentication) {

        return ResponseEntity.ok(
                wishlistService.getMyWishlist(authentication.getName()));
    }

    @GetMapping("/sort")
    public ResponseEntity<List<WishlistItem>> sortWishlist(
            Authentication authentication,
            @RequestParam(defaultValue = "price") String sortBy,
            @RequestParam(defaultValue = "asc") String direction) {

        return ResponseEntity.ok(
                wishlistService.sortWishlist(
                        authentication.getName(), sortBy, direction));
    }

    @GetMapping("/search")
    public ResponseEntity<List<WishlistItem>> searchWishlist(
            Authentication authentication,
            @RequestParam String productName) {

        return ResponseEntity.ok(
                wishlistService.searchWishlist(
                        authentication.getName(), productName));
    }

    @GetMapping("/stock-status")
    public ResponseEntity<List<WishlistStockResponse>> getWishlistStockStatus(
            Authentication authentication) {

        return ResponseEntity.ok(
                wishlistService.getWishlistWithStockStatus(
                        authentication.getName()));
    }

    @DeleteMapping("/{productId}")
    public ResponseEntity<String> removeProduct(
            Authentication authentication,
            @PathVariable Long productId) {

        wishlistService.removeProduct(
                authentication.getName(), productId);

        return ResponseEntity.ok("Product removed from wishlist");
    }

    @GetMapping("/count")
    public ResponseEntity<Long> getWishlistCount(
            Authentication authentication) {

        return ResponseEntity.ok(
                wishlistService.getWishlistCount(authentication.getName()));
    }

    @DeleteMapping
    public ResponseEntity<String> clearWishlist(
            Authentication authentication) {

        wishlistService.clearWishlist(authentication.getName());

        return ResponseEntity.ok("Wishlist cleared successfully");
    }
}
