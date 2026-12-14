package com.shopsphere.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.Data;

@Data
public class AdminOrderStatusRequest {

    @NotBlank(message = "Order status is required")
    @Pattern(regexp = "PLACED|SHIPPED|DELIVERED|CANCELLED", message = "Invalid order status")
    private String orderStatus;
}