package com.shopsphere.controller;

import com.shopsphere.dto.AdminUserRoleRequest;
import com.shopsphere.dto.UserResponse;
import com.shopsphere.service.AdminService;

import jakarta.validation.Valid;

import org.springframework.web.bind.annotation.*;

import java.util.List;
import com.shopsphere.dto.AdminUserStatusRequest;
import org.springframework.security.core.Authentication;
import com.shopsphere.dto.AdminOrderStatusRequest;
import com.shopsphere.dto.PaymentResponse;
import com.shopsphere.service.PaymentService;
import com.shopsphere.dto.AdminDashboardResponse;

@RestController
@RequestMapping("/api/admin")
public class AdminController {

    private final AdminService adminService;
    private final PaymentService paymentService;

    public AdminController(
            AdminService adminService,
            PaymentService paymentService) {

        this.adminService = adminService;
        this.paymentService = paymentService;
    }

    @GetMapping("/test")
    public String adminTest() {
        return "Admin access successful!";
    }

    @PutMapping("/users/{userId}/role")
    public String updateUserRole(
            @PathVariable Long userId,
            @Valid @RequestBody AdminUserRoleRequest request) {

        return adminService.updateUserRole(userId, request);
    }

    @GetMapping("/users")
    public List<UserResponse> getAllUsers() {
        return adminService.getAllUsers();
    }

    @GetMapping("/users/{userId}")
    public UserResponse getUserById(@PathVariable Long userId) {
        return adminService.getUserById(userId);
    }

    @PutMapping("/users/{userId}/status")
    public String updateUserStatus(
            @PathVariable Long userId,
            @Valid @RequestBody AdminUserStatusRequest request,
            Authentication authentication) {

        return adminService.updateUserStatus(
                userId,
                request,
                authentication.getName());
    }

    @PutMapping("/orders/{orderId}/status")
    public String updateOrderStatus(
            @PathVariable Long orderId,
            @Valid @RequestBody AdminOrderStatusRequest request) {

        return adminService.updateOrderStatus(orderId, request);
    }

    @GetMapping("/payments")
    public List<PaymentResponse> getAllPayments() {
        return paymentService.getAllPayments();
    }

    @GetMapping("/dashboard")
    public AdminDashboardResponse getDashboardStatistics() {
        return adminService.getDashboardStatistics();
    }

}
