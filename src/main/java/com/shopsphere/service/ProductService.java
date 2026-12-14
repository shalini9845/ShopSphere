package com.shopsphere.service;

import com.shopsphere.entity.Product;
import com.shopsphere.repository.ProductRepository;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;

@Service
public class ProductService {

    private static final org.slf4j.Logger logger = org.slf4j.LoggerFactory.getLogger(ProductService.class);

    private final ProductRepository productRepository;

    public ProductService(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    public Product addProduct(Product product) {
        logger.info("Adding new product: {}", product.getName());

        Product savedProduct = productRepository.save(product);

        logger.info("Product added successfully with ID: {}", savedProduct.getId());

        return savedProduct;
    }

    public List<Product> getAllProducts() {
        return productRepository.findAll();
    }

    public Page<Product> getProductsWithPagination(
            int page, int size, String sortBy, String direction) {

        if (page < 0 || size <= 0) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Page must be 0 or greater and size must be greater than 0");
        }

        if (!List.of("id", "name", "price", "stock").contains(sortBy)) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Invalid sorting field");
        }

        PageRequest pageRequest;

        if (direction.equalsIgnoreCase("desc")) {
            pageRequest = PageRequest.of(
                    page, size,
                    org.springframework.data.domain.Sort.Direction.DESC,
                    sortBy);
        } else if (direction.equalsIgnoreCase("asc")) {
            pageRequest = PageRequest.of(
                    page, size,
                    org.springframework.data.domain.Sort.Direction.ASC,
                    sortBy);
        } else {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Direction must be asc or desc");
        }

        return productRepository.findAll(pageRequest);
    }

    public Product getProductById(Long id) {
        logger.info("Fetching product with ID: {}", id);

        return productRepository.findById(id)
                .orElseThrow(() -> {
                    logger.warn("Product not found with ID: {}", id);

                    return new ResponseStatusException(
                            HttpStatus.NOT_FOUND,
                            "Product not found");
                });
    }

    public Page<Product> searchProductsWithPagination(
            String name, int page, int size,
            String sortBy, String direction) {

        if (page < 0 || size <= 0) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Invalid page or size");
        }

        if (!List.of("id", "name", "price", "stock").contains(sortBy)) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Invalid sorting field");
        }

        if (!direction.equalsIgnoreCase("asc")
                && !direction.equalsIgnoreCase("desc")) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Direction must be asc or desc");
        }

        PageRequest pageRequest = PageRequest.of(
                page, size,
                direction.equalsIgnoreCase("desc")
                        ? org.springframework.data.domain.Sort.Direction.DESC
                        : org.springframework.data.domain.Sort.Direction.ASC,
                sortBy);

        return productRepository.findByNameContainingIgnoreCase(
                name, pageRequest);
    }

    public Product updateProduct(Long id, Product updatedProduct) {

        Product product = getProductById(id);

        product.setName(updatedProduct.getName());
        product.setDescription(updatedProduct.getDescription());
        product.setPrice(updatedProduct.getPrice());
        product.setStock(updatedProduct.getStock());
        product.setCategory(updatedProduct.getCategory());

        return productRepository.save(product);
    }

    public void deleteProduct(Long id) {
        Product product = getProductById(id);
        productRepository.delete(product);
    }

    public List<Product> searchProducts(String name) {
        return productRepository.findByNameContainingIgnoreCase(name);
    }

    public List<Product> filterProductsByPrice(
            BigDecimal minPrice, BigDecimal maxPrice) {

        if (minPrice.compareTo(maxPrice) > 0) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Minimum price cannot be greater than maximum price");
        }

        return productRepository.findByPriceBetween(minPrice, maxPrice);
    }

    public List<Product> filterProductsByCategory(Long categoryId) {

        return productRepository.findByCategoryId(categoryId);
    }

    public Page<Product> searchAndFilterProducts(
            String name, Long categoryId,
            int page, int size,
            String sortBy, String direction) {

        if (page < 0 || size <= 0) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Invalid page or size");
        }

        if (!List.of("id", "name", "price", "stock").contains(sortBy)) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Invalid sorting field");
        }

        if (!direction.equalsIgnoreCase("asc")
                && !direction.equalsIgnoreCase("desc")) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Direction must be asc or desc");
        }

        PageRequest pageRequest = PageRequest.of(
                page, size,
                direction.equalsIgnoreCase("desc")
                        ? org.springframework.data.domain.Sort.Direction.DESC
                        : org.springframework.data.domain.Sort.Direction.ASC,
                sortBy);

        return productRepository
                .findByNameContainingIgnoreCaseAndCategoryId(
                        name, categoryId, pageRequest);
    }
}
