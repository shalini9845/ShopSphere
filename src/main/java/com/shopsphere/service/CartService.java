package com.shopsphere.service;

import com.shopsphere.entity.CartItem;
import com.shopsphere.entity.User;
import com.shopsphere.entity.Product;

import com.shopsphere.repository.CartRepository;
import com.shopsphere.repository.UserRepository;
import com.shopsphere.repository.ProductRepository;

import org.springframework.stereotype.Service;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.ArrayList;
import com.shopsphere.dto.CartResponse;
import com.shopsphere.dto.CartItemResponse;
import java.math.BigDecimal;
import com.shopsphere.repository.WishlistRepository;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CartService {

    private final CartRepository cartRepository;
    private final UserRepository userRepository;
    private final ProductRepository productRepository;
    private final WishlistRepository wishlistRepository;

    public CartService(
            CartRepository cartRepository,
            UserRepository userRepository,
            ProductRepository productRepository,
            WishlistRepository wishlistRepository) {

        this.cartRepository = cartRepository;
        this.userRepository = userRepository;
        this.productRepository = productRepository;
        this.wishlistRepository = wishlistRepository;
    }

    public CartItem addProductToCart(String email, Long productId) {

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "User not found"));

        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Product not found"));

        if (product.getStock() <= 0) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Product is out of stock");
        }

        CartItem existingItem = cartRepository
                .findByUserIdAndProductId(user.getId(), productId)
                .orElse(null);

        if (existingItem != null) {

            if (existingItem.getQuantity() >= product.getStock()) {
                throw new ResponseStatusException(
                        HttpStatus.CONFLICT,
                        "Requested quantity exceeds available stock");
            }

            existingItem.setQuantity(existingItem.getQuantity() + 1);

            return cartRepository.save(existingItem);
        }

        CartItem cartItem = new CartItem();

        cartItem.setUser(user);
        cartItem.setProduct(product);
        cartItem.setQuantity(1);

        return cartRepository.save(cartItem);
    }

    public List<CartItem> getMyCart(String email) {

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "User not found"));

        return cartRepository.findByUserId(user.getId());
    }

    public CartItem updateQuantity(
            String email, Long productId, Integer quantity) {

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "User not found"));

        CartItem cartItem = cartRepository
                .findByUserIdAndProductId(user.getId(), productId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Product not found in cart"));

        if (quantity <= 0) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Quantity must be greater than zero");
        }

        if (quantity > cartItem.getProduct().getStock()) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Requested quantity exceeds available stock");
        }

        cartItem.setQuantity(quantity);

        return cartRepository.save(cartItem);
    }

    public List<CartItem> addMultipleProducts(
            String email, List<Long> productIds) {

        List<CartItem> addedItems = new ArrayList<>();

        for (Long productId : productIds) {

            CartItem item = addProductToCart(email, productId);

            addedItems.add(item);
        }

        return addedItems;
    }

    public void removeProductFromCart(String email, Long productId) {

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "User not found"));

        CartItem cartItem = cartRepository
                .findByUserIdAndProductId(user.getId(), productId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Product not found in cart"));

        cartRepository.delete(cartItem);
    }

    public CartResponse getCartTotal(String email) {

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "User not found"));

        List<CartItem> cartItems = cartRepository.findByUserId(user.getId());

        List<CartItemResponse> responseItems = new ArrayList<>();

        BigDecimal totalAmount = BigDecimal.ZERO;
        int totalItems = 0;

        for (CartItem item : cartItems) {

            CartItemResponse response = new CartItemResponse();

            BigDecimal price = item.getProduct().getPrice();

            BigDecimal subtotal = price.multiply(
                    BigDecimal.valueOf(item.getQuantity()));

            response.setProductId(item.getProduct().getId());
            response.setProductName(item.getProduct().getName());
            response.setPrice(price);
            response.setQuantity(item.getQuantity());
            response.setSubtotal(subtotal);

            responseItems.add(response);

            totalAmount = totalAmount.add(subtotal);
            totalItems += item.getQuantity();
        }

        CartResponse cartResponse = new CartResponse();

        cartResponse.setItems(responseItems);
        cartResponse.setTotalAmount(totalAmount);
        cartResponse.setTotalItems(totalItems);

        return cartResponse;
    }

    @Transactional
    public CartItem moveWishlistProductToCart(
            String email, Long productId) {

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "User not found"));

        wishlistRepository.findByUserIdAndProductId(
                user.getId(), productId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Product not found in wishlist"));

        CartItem cartItem = addProductToCart(email, productId);

        wishlistRepository.deleteByUserIdAndProductId(
                user.getId(), productId);

        return cartItem;
    }

    @Transactional
    public void clearCart(String email) {

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "User not found"));

        cartRepository.deleteByUserId(user.getId());
    }
}
