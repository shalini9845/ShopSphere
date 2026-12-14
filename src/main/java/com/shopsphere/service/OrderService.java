package com.shopsphere.service;

import com.shopsphere.dto.OrderResponse;
import com.shopsphere.dto.OrderItemResponse;
import com.shopsphere.entity.Order;
import com.shopsphere.entity.OrderItem;
import com.shopsphere.entity.CartItem;
import com.shopsphere.entity.User;
import com.shopsphere.entity.Product;

import com.shopsphere.repository.OrderRepository;
import com.shopsphere.repository.OrderItemRepository;
import com.shopsphere.repository.CartRepository;
import com.shopsphere.repository.UserRepository;
import com.shopsphere.repository.ProductRepository;

import org.springframework.stereotype.Service;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
public class OrderService {

    private static final org.slf4j.Logger logger = org.slf4j.LoggerFactory.getLogger(OrderService.class);

    private final OrderRepository orderRepository;
    private final OrderItemRepository orderItemRepository;
    private final CartRepository cartRepository;
    private final UserRepository userRepository;
    private final ProductRepository productRepository;

    public OrderService(
            OrderRepository orderRepository,
            OrderItemRepository orderItemRepository,
            CartRepository cartRepository,
            UserRepository userRepository,
            ProductRepository productRepository) {

        this.orderRepository = orderRepository;
        this.orderItemRepository = orderItemRepository;
        this.cartRepository = cartRepository;
        this.userRepository = userRepository;
        this.productRepository = productRepository;
    }

    @Transactional
    public OrderResponse placeOrder(String email) {

        logger.info("Placing order for user: {}", email);

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "User not found"));

        List<CartItem> cartItems = cartRepository.findByUserId(user.getId());

        if (cartItems.isEmpty()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Cart is empty");
        }

        BigDecimal totalAmount = BigDecimal.ZERO;

        for (CartItem cartItem : cartItems) {

            Product product = cartItem.getProduct();

            if (product.getStock() < cartItem.getQuantity()) {
                throw new ResponseStatusException(
                        HttpStatus.CONFLICT,
                        "Insufficient stock for product: "
                                + product.getName());
            }

            BigDecimal subtotal = product.getPrice().multiply(
                    BigDecimal.valueOf(cartItem.getQuantity()));

            totalAmount = totalAmount.add(subtotal);
        }

        Order order = new Order();

        order.setUser(user);
        order.setTotalAmount(totalAmount);
        order.setOrderStatus("PLACED");
        order.setOrderDate(LocalDateTime.now());

        order = orderRepository.save(order);

        logger.info("Order created successfully with ID: {}", order.getId());

        List<OrderItemResponse> responseItems = new ArrayList<>();

        for (CartItem cartItem : cartItems) {

            Product product = cartItem.getProduct();

            product.setStock(
                    product.getStock() - cartItem.getQuantity());

            productRepository.save(product);

            OrderItem orderItem = new OrderItem();

            orderItem.setOrder(order);
            orderItem.setProduct(product);
            orderItem.setQuantity(cartItem.getQuantity());
            orderItem.setPrice(product.getPrice());

            orderItemRepository.save(orderItem);

            OrderItemResponse itemResponse = new OrderItemResponse();

            itemResponse.setProductId(product.getId());
            itemResponse.setProductName(product.getName());
            itemResponse.setQuantity(cartItem.getQuantity());
            itemResponse.setPrice(product.getPrice());
            itemResponse.setSubtotal(
                    product.getPrice().multiply(
                            BigDecimal.valueOf(cartItem.getQuantity())));

            responseItems.add(itemResponse);
        }

        cartRepository.deleteByUserId(user.getId());

        OrderResponse response = new OrderResponse();

        response.setOrderId(order.getId());
        response.setTotalAmount(order.getTotalAmount());
        response.setOrderStatus(order.getOrderStatus());
        response.setOrderDate(order.getOrderDate());
        response.setItems(responseItems);

        return response;
    }

    public List<OrderResponse> getMyOrders(String email) {
        logger.info("Fetching order history for user: {}", email);

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "User not found"));

        List<Order> orders = orderRepository.findByUserId(user.getId());

        List<OrderResponse> responses = new ArrayList<>();

        for (Order order : orders) {

            List<OrderItem> orderItems = orderItemRepository.findByOrderId(order.getId());

            List<OrderItemResponse> itemResponses = new ArrayList<>();

            for (OrderItem item : orderItems) {

                OrderItemResponse itemResponse = new OrderItemResponse();

                itemResponse.setProductId(item.getProduct().getId());
                itemResponse.setProductName(item.getProduct().getName());
                itemResponse.setQuantity(item.getQuantity());
                itemResponse.setPrice(item.getPrice());

                itemResponse.setSubtotal(
                        item.getPrice().multiply(
                                BigDecimal.valueOf(item.getQuantity())));

                itemResponses.add(itemResponse);
            }

            OrderResponse response = new OrderResponse();

            response.setOrderId(order.getId());
            response.setTotalAmount(order.getTotalAmount());
            response.setOrderStatus(order.getOrderStatus());
            response.setOrderDate(order.getOrderDate());
            response.setItems(itemResponses);

            responses.add(response);
        }
        logger.info("Total orders found: {}", responses.size());

        return responses;
    }

    public OrderResponse getOrderById(String email, Long orderId) {

        logger.info("Fetching order ID: {} for user: {}", orderId, email);

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "User not found"));

        Order order = orderRepository.findByIdAndUserId(
                orderId, user.getId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Order not found"));

        List<OrderItem> orderItems = orderItemRepository.findByOrderId(order.getId());

        List<OrderItemResponse> itemResponses = new ArrayList<>();

        for (OrderItem item : orderItems) {

            OrderItemResponse itemResponse = new OrderItemResponse();

            itemResponse.setProductId(item.getProduct().getId());
            itemResponse.setProductName(item.getProduct().getName());
            itemResponse.setQuantity(item.getQuantity());
            itemResponse.setPrice(item.getPrice());

            itemResponse.setSubtotal(
                    item.getPrice().multiply(
                            BigDecimal.valueOf(item.getQuantity())));

            itemResponses.add(itemResponse);
        }

        OrderResponse response = new OrderResponse();

        response.setOrderId(order.getId());
        response.setTotalAmount(order.getTotalAmount());
        response.setOrderStatus(order.getOrderStatus());
        response.setOrderDate(order.getOrderDate());
        response.setItems(itemResponses);
        logger.info("Order fetched successfully with ID: {}", orderId);

        return response;
    }

    @Transactional
    public String cancelOrder(String email, Long orderId) {

        logger.info("Cancellation requested for order ID: {} by user: {}",
                orderId, email);

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "User not found"));

        Order order = orderRepository.findByIdAndUserId(
                orderId, user.getId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Order not found"));

        if (!order.getOrderStatus().equals("PLACED")) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Only placed orders can be cancelled");
        }

        List<OrderItem> orderItems = orderItemRepository.findByOrderId(order.getId());

        for (OrderItem item : orderItems) {

            Product product = item.getProduct();

            product.setStock(
                    product.getStock() + item.getQuantity());

            productRepository.save(product);
        }

        order.setOrderStatus("CANCELLED");

        orderRepository.save(order);
        logger.info("Order cancelled successfully with ID: {}", orderId);

        return "Order cancelled successfully";
    }

    public List<OrderResponse> getAllOrders() {
        logger.info("Admin is fetching all orders");

        List<Order> orders = orderRepository.findAll();

        List<OrderResponse> responses = new ArrayList<>();

        for (Order order : orders) {

            List<OrderItem> orderItems = orderItemRepository.findByOrderId(order.getId());

            List<OrderItemResponse> itemResponses = new ArrayList<>();

            for (OrderItem item : orderItems) {

                OrderItemResponse itemResponse = new OrderItemResponse();

                itemResponse.setProductId(item.getProduct().getId());
                itemResponse.setProductName(item.getProduct().getName());
                itemResponse.setQuantity(item.getQuantity());
                itemResponse.setPrice(item.getPrice());

                itemResponse.setSubtotal(
                        item.getPrice().multiply(
                                BigDecimal.valueOf(item.getQuantity())));

                itemResponses.add(itemResponse);
            }

            OrderResponse response = new OrderResponse();

            response.setOrderId(order.getId());
            response.setTotalAmount(order.getTotalAmount());
            response.setOrderStatus(order.getOrderStatus());
            response.setOrderDate(order.getOrderDate());
            response.setItems(itemResponses);

            responses.add(response);
        }
        logger.info("Total orders retrieved by admin: {}", responses.size());

        return responses;
    }

}
