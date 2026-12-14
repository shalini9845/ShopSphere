package com.shopsphere.service;

import com.shopsphere.dto.AdminUserRoleRequest;
import com.shopsphere.dto.UserResponse;
import com.shopsphere.entity.User;
import com.shopsphere.repository.UserRepository;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import com.shopsphere.dto.AdminUserStatusRequest;
import com.shopsphere.dto.AdminOrderStatusRequest;
import com.shopsphere.entity.Order;
import com.shopsphere.entity.OrderItem;
import com.shopsphere.entity.Product;
import com.shopsphere.repository.OrderRepository;
import com.shopsphere.repository.OrderItemRepository;
import com.shopsphere.repository.ProductRepository;
import com.shopsphere.dto.AdminDashboardResponse;
import com.shopsphere.repository.CategoryRepository;
import com.shopsphere.repository.PaymentRepository;

@Service
public class AdminService {

    private final UserRepository userRepository;
    private final OrderRepository orderRepository;
    private final OrderItemRepository orderItemRepository;
    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;
    private final PaymentRepository paymentRepository;

    public AdminService(
            UserRepository userRepository,
            OrderRepository orderRepository,
            OrderItemRepository orderItemRepository,
            ProductRepository productRepository,
            CategoryRepository categoryRepository,
            PaymentRepository paymentRepository) {

        this.userRepository = userRepository;
        this.orderRepository = orderRepository;
        this.orderItemRepository = orderItemRepository;
        this.productRepository = productRepository;
        this.categoryRepository = categoryRepository;
        this.paymentRepository = paymentRepository;
    }

    @Transactional
    public String updateUserRole(Long userId, AdminUserRoleRequest request) {

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "User not found"));

        user.setRole(request.getRole());

        userRepository.save(user);

        return "User role updated successfully to " + request.getRole();
    }

    @Transactional(readOnly = true)
    public List<UserResponse> getAllUsers() {

        return userRepository.findAll()
                .stream()
                .map(user -> {

                    UserResponse response = new UserResponse();

                    response.setId(user.getId());
                    response.setName(user.getName());
                    response.setEmail(user.getEmail());
                    response.setRole(user.getRole());

                    return response;
                })
                .toList();
    }

    @Transactional(readOnly = true)
    public UserResponse getUserById(Long userId) {

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "User not found"));

        UserResponse response = new UserResponse();

        response.setId(user.getId());
        response.setName(user.getName());
        response.setEmail(user.getEmail());
        response.setRole(user.getRole());

        return response;
    }

    @Transactional
    public String updateUserStatus(
            Long userId,
            AdminUserStatusRequest request,
            String adminEmail) {

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "User not found"));

        if (user.getEmail().equals(adminEmail)
                && !request.getActive()) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Admin cannot deactivate their own account");
        }

        user.setActive(request.getActive());

        userRepository.save(user);

        if (request.getActive()) {
            return "User account activated successfully";
        }

        return "User account deactivated successfully";
    }

    @Transactional
    public String updateOrderStatus(
            Long orderId,
            AdminOrderStatusRequest request) {

        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Order not found"));

        String currentStatus = order.getOrderStatus();
        String newStatus = request.getOrderStatus();

        if (currentStatus.equals("CANCELLED")) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Cancelled order status cannot be changed");
        }

        if (currentStatus.equals("DELIVERED")) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Delivered order status cannot be changed");
        }

        if (newStatus.equals("CANCELLED")) {

            List<OrderItem> orderItems = orderItemRepository.findByOrderId(orderId);

            for (OrderItem item : orderItems) {

                Product product = item.getProduct();

                product.setStock(
                        product.getStock() + item.getQuantity());

                productRepository.save(product);
            }
        }

        order.setOrderStatus(newStatus);
        orderRepository.save(order);

        return "Order status updated successfully to " + newStatus;
    }

    @Transactional(readOnly = true)
    public AdminDashboardResponse getDashboardStatistics() {

        AdminDashboardResponse response = new AdminDashboardResponse();

        response.setTotalUsers(userRepository.count());
        response.setActiveUsers(userRepository.countByActiveTrue());
        response.setInactiveUsers(userRepository.countByActiveFalse());

        response.setTotalProducts(productRepository.count());
        response.setTotalCategories(categoryRepository.count());

        response.setTotalOrders(orderRepository.count());
        response.setTotalPayments(paymentRepository.count());

        response.setSuccessfulPayments(
                paymentRepository.countByPaymentStatus("SUCCESS"));

        response.setFailedPayments(
                paymentRepository.countByPaymentStatus("FAILED"));

        response.setRefundedPayments(
                paymentRepository.countByPaymentStatus("REFUNDED"));

        response.setTotalRevenue(
                paymentRepository.getTotalAmountByPaymentStatus("SUCCESS"));

        return response;
    }

}
