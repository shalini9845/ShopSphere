package com.shopsphere;

import com.shopsphere.service.ProductService;
import com.shopsphere.entity.Product;
import com.shopsphere.repository.ProductRepository;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import java.util.Optional;
import org.springframework.web.server.ResponseStatusException;
import java.math.BigDecimal;
import java.util.List;

@ExtendWith(MockitoExtension.class)
class ProductServiceTest {

    @Mock
    private ProductRepository productRepository;

    @InjectMocks
    private ProductService productService;

    @Test
    void testAddProduct() {

        Product product = new Product();
        product.setName("Test Laptop");

        when(productRepository.save(product)).thenReturn(product);

        Product savedProduct = productService.addProduct(product);

        assertNotNull(savedProduct);
        assertEquals("Test Laptop", savedProduct.getName());

        verify(productRepository, times(1)).save(product);
    }

    @Test
    void testGetProductById() {

        Product product = new Product();
        product.setName("Samsung Laptop");

        when(productRepository.findById(1L))
                .thenReturn(Optional.of(product));

        Product foundProduct = productService.getProductById(1L);

        assertNotNull(foundProduct);
        assertEquals("Samsung Laptop", foundProduct.getName());

        verify(productRepository, times(1)).findById(1L);
    }

    @Test
    void testGetProductByIdNotFound() {

        when(productRepository.findById(99L))
                .thenReturn(Optional.empty());

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> productService.getProductById(99L));

        assertEquals(404, exception.getStatusCode().value());

        verify(productRepository, times(1)).findById(99L);
    }

    @Test
    void testFilterProductsByPrice() {

        Product product = new Product();
        product.setName("Gaming Laptop");
        product.setPrice(new BigDecimal("50000"));

        List<Product> products = List.of(product);

        when(productRepository.findByPriceBetween(
                new BigDecimal("30000"),
                new BigDecimal("60000"))).thenReturn(products);

        List<Product> result = productService.filterProductsByPrice(
                new BigDecimal("30000"),
                new BigDecimal("60000"));

        assertEquals(1, result.size());
        assertEquals("Gaming Laptop", result.get(0).getName());

        verify(productRepository, times(1)).findByPriceBetween(
                new BigDecimal("30000"),
                new BigDecimal("60000"));
    }

    @Test
    void testFilterProductsByPriceInvalidRange() {

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> productService.filterProductsByPrice(
                        new BigDecimal("60000"),
                        new BigDecimal("30000")));

        assertEquals(400, exception.getStatusCode().value());

        verify(productRepository, never()).findByPriceBetween(
                any(BigDecimal.class),
                any(BigDecimal.class));
    }
}