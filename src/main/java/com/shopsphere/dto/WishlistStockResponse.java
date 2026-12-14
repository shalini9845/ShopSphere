package com.shopsphere.dto;

import lombok.Data;
import java.math.BigDecimal;

@Data
public class WishlistStockResponse {

    private Long productId;
    private String productName;
    private Integer stock;
    private String stockStatus;
    private BigDecimal price;

    private BigDecimal priceWhenAdded;
    private boolean priceDropped;
}