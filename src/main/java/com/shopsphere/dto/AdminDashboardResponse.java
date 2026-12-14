package com.shopsphere.dto;

import lombok.Data;
import java.math.BigDecimal;

@Data
public class AdminDashboardResponse {

    private long totalUsers;
    private long activeUsers;
    private long inactiveUsers;

    private long totalProducts;
    private long totalCategories;

    private long totalOrders;
    private long totalPayments;

    private long successfulPayments;
    private long failedPayments;
    private long refundedPayments;

    private BigDecimal totalRevenue;
}
