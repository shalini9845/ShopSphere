package com.shopsphere.service;

import com.shopsphere.entity.User;
import com.shopsphere.entity.Product;
import com.shopsphere.entity.WishlistItem;
import com.shopsphere.repository.UserRepository;
import com.shopsphere.repository.ProductRepository;
import com.shopsphere.repository.WishlistRepository;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import org.springframework.transaction.annotation.Transactional;
import com.shopsphere.dto.WishlistStockResponse;

@Service
public class WishlistService {

    private final WishlistRepository wishlistRepository;
    private final UserRepository userRepository;
    private final ProductRepository productRepository;

    public WishlistService(
            WishlistRepository wishlistRepository,
            UserRepository userRepository,
            ProductRepository productRepository) {

        this.wishlistRepository = wishlistRepository;
        this.userRepository = userRepository;
        this.productRepository = productRepository;
    }

    public WishlistItem addProductToWishlist(String email, Long productId) {

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new RuntimeException("Product not found"));

        boolean alreadyExists = wishlistRepository.existsByUserIdAndProductId(
                user.getId(), productId);

        if (alreadyExists) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Product already exists in wishlist");
        }

        WishlistItem item = new WishlistItem();
        item.setUser(user);
        item.setProduct(product);
        item.setPriceWhenAdded(product.getPrice());

        return wishlistRepository.save(item);
    }

    public List<WishlistItem> addMultipleProducts(
            String email, List<Long> productIds) {

        List<WishlistItem> addedItems = new ArrayList<>();

        for (Long productId : productIds) {

            boolean alreadyExists = wishlistRepository
                    .existsByUserIdAndProductId(
                            userRepository.findByEmail(email)
                                    .orElseThrow(() -> new RuntimeException("User not found"))
                                    .getId(),
                            productId);

            if (!alreadyExists) {
                addedItems.add(addProductToWishlist(email, productId));
            }
        }

        return addedItems;
    }

    public List<WishlistItem> getMyWishlist(String email) {

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        return wishlistRepository.findByUserId(user.getId());
    }

    public List<WishlistItem> sortWishlist(
            String email, String sortBy, String direction) {

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        if (!sortBy.equalsIgnoreCase("price")
                && !sortBy.equalsIgnoreCase("name")) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Invalid sort field. Use price or name");
        }

        if (!direction.equalsIgnoreCase("asc")
                && !direction.equalsIgnoreCase("desc")) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Invalid direction. Use asc or desc");
        }

        org.springframework.data.domain.Sort sort = org.springframework.data.domain.Sort.by(
                direction.equalsIgnoreCase("desc")
                        ? org.springframework.data.domain.Sort.Direction.DESC
                        : org.springframework.data.domain.Sort.Direction.ASC,
                "product." + sortBy.toLowerCase());

        return wishlistRepository.findByUserId(user.getId(), sort);
    }

    public List<WishlistItem> searchWishlist(
            String email, String productName) {

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        return wishlistRepository
                .findByUserIdAndProductNameContainingIgnoreCase(
                        user.getId(), productName);
    }

    public List<WishlistStockResponse> getWishlistWithStockStatus(String email) {

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        List<WishlistItem> wishlist = wishlistRepository.findByUserId(user.getId());

        List<WishlistStockResponse> response = new ArrayList<>();

        for (WishlistItem item : wishlist) {

            WishlistStockResponse dto = new WishlistStockResponse();

            dto.setProductId(item.getProduct().getId());
            dto.setProductName(item.getProduct().getName());
            dto.setStock(item.getProduct().getStock());
            dto.setPrice(item.getProduct().getPrice());
            dto.setPriceWhenAdded(item.getPriceWhenAdded());

            dto.setPriceDropped(
                    item.getProduct().getPrice()
                            .compareTo(item.getPriceWhenAdded()) < 0);

            if (item.getProduct().getStock() > 0) {
                dto.setStockStatus("In Stock");
            } else {
                dto.setStockStatus("Out of Stock");
            }

            response.add(dto);
        }

        return response;
    }

    @Transactional
    public void removeProduct(String email, Long productId) {

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        wishlistRepository.deleteByUserIdAndProductId(
                user.getId(), productId);
    }

    public long getWishlistCount(String email) {

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        return wishlistRepository.countByUserId(user.getId());
    }

    @Transactional
    public void clearWishlist(String email) {

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        wishlistRepository.deleteByUserId(user.getId());
    }
}
