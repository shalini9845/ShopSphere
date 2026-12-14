package com.shopsphere.dto;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
public class OrderResponse {

    private Long orderId;

    private BigDecimal totalAmount;

    private String orderStatus;

    private LocalDateTime orderDate;

    private List<OrderItemResponse> items;
}
