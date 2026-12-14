package com.shopsphere.service;

import com.shopsphere.dto.PaymentRequest;
import com.shopsphere.dto.PaymentResponse;

import com.shopsphere.entity.Payment;
import com.shopsphere.entity.User;
import com.shopsphere.entity.Order;
import com.shopsphere.entity.PaymentAuditLog;

import com.shopsphere.repository.PaymentRepository;
import com.shopsphere.repository.UserRepository;
import com.shopsphere.repository.OrderRepository;
import com.shopsphere.repository.PaymentAuditLogRepository;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.UUID;
import com.shopsphere.dto.RefundRequest;

@Service
public class PaymentService {

    private final PaymentRepository paymentRepository;
    private final UserRepository userRepository;
    private final OrderRepository orderRepository;
    private final PaymentAuditLogRepository paymentAuditLogRepository;

    public PaymentService(
            PaymentRepository paymentRepository,
            UserRepository userRepository,
            OrderRepository orderRepository,
            PaymentAuditLogRepository paymentAuditLogRepository) {

        this.paymentRepository = paymentRepository;
        this.userRepository = userRepository;
        this.orderRepository = orderRepository;
        this.paymentAuditLogRepository = paymentAuditLogRepository;
    }

    @Transactional
    public PaymentResponse makePayment(String email, PaymentRequest request) {

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "User not found"));

        Order order = orderRepository.findByIdAndUserId(
                request.getOrderId(), user.getId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Order not found"));

        if (!"PLACED".equals(order.getOrderStatus())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Payment is allowed only for placed orders");
        }

        if (request.getAmount() == null ||
                request.getAmount().compareTo(order.getTotalAmount()) != 0) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Payment amount does not match order total");
        }

        if (request.getPaymentMethod() == null ||
                request.getPaymentMethod().isBlank()) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Payment method is required");
        }

        String method = request.getPaymentMethod().toUpperCase();

        if (!java.util.List.of(
                "UPI", "CREDIT_CARD", "DEBIT_CARD",
                "NET_BANKING", "COD").contains(method)) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Invalid payment method");
        }

        Payment payment = paymentRepository.findByOrderId(order.getId())
                .orElse(null);

        if (payment != null &&
                "SUCCESS".equals(payment.getPaymentStatus())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Order has already been paid");
        }

        if (payment == null) {
            payment = new Payment();
            payment.setUser(user);
            payment.setOrder(order);
        }

        // Previous payment status save karna
        String oldStatus = payment.getPaymentStatus();

        payment.setAmount(order.getTotalAmount());
        payment.setPaymentMethod(method);
        payment.setTransactionId("TXN-" + UUID.randomUUID());
        payment.setPaymentDate(LocalDateTime.now());

        if (method.equals("COD")) {

            payment.setPaymentStatus("PENDING");

        } else if (Boolean.TRUE.equals(request.getSimulateFailure())) {

            payment.setPaymentStatus("FAILED");

        } else {

            payment.setPaymentStatus("SUCCESS");
        }

        payment = paymentRepository.save(payment);

        // Payment Audit Log create karna
        PaymentAuditLog auditLog = new PaymentAuditLog();

        auditLog.setPayment(payment);
        auditLog.setAction(
                oldStatus == null ? "PAYMENT_ATTEMPT" : "PAYMENT_RETRY");
        auditLog.setOldStatus(oldStatus);
        auditLog.setNewStatus(payment.getPaymentStatus());
        auditLog.setDetails(
                "Payment method: " + method +
                        ", Transaction ID: " + payment.getTransactionId());
        auditLog.setCreatedAt(LocalDateTime.now());

        paymentAuditLogRepository.save(auditLog);

        PaymentResponse response = new PaymentResponse();

        response.setPaymentId(payment.getId());
        response.setOrderId(order.getId());
        response.setAmount(payment.getAmount());
        response.setPaymentMethod(payment.getPaymentMethod());
        response.setPaymentStatus(payment.getPaymentStatus());
        response.setTransactionId(payment.getTransactionId());
        response.setPaymentDate(payment.getPaymentDate());

        return response;
    }

    public java.util.List<PaymentResponse> getPaymentHistory(String email) {

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "User not found"));

        java.util.List<Payment> payments = paymentRepository.findByUserId(user.getId());

        return payments.stream().map(payment -> {

            PaymentResponse response = new PaymentResponse();

            response.setPaymentId(payment.getId());
            response.setOrderId(payment.getOrder().getId());
            response.setAmount(payment.getAmount());
            response.setPaymentMethod(payment.getPaymentMethod());
            response.setPaymentStatus(payment.getPaymentStatus());
            response.setTransactionId(payment.getTransactionId());
            response.setPaymentDate(payment.getPaymentDate());

            return response;

        }).toList();
    }

    public PaymentResponse getPaymentById(String email, Long paymentId) {

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "User not found"));

        Payment payment = paymentRepository.findByIdAndUserId(
                paymentId, user.getId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Payment not found"));

        PaymentResponse response = new PaymentResponse();

        response.setPaymentId(payment.getId());
        response.setOrderId(payment.getOrder().getId());
        response.setAmount(payment.getAmount());
        response.setPaymentMethod(payment.getPaymentMethod());
        response.setPaymentStatus(payment.getPaymentStatus());
        response.setTransactionId(payment.getTransactionId());
        response.setPaymentDate(payment.getPaymentDate());

        return response;
    }

    @Transactional
    public PaymentResponse refundPayment(
            String email, Long paymentId, RefundRequest request) {

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "User not found"));

        Payment payment = paymentRepository.findByIdAndUserId(
                paymentId, user.getId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Payment not found"));

        if (!"SUCCESS".equals(payment.getPaymentStatus())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Only successful payments can be refunded");
        }

        String oldStatus = payment.getPaymentStatus();

        payment.setPaymentStatus("REFUNDED");
        payment.setPaymentDate(LocalDateTime.now());

        payment = paymentRepository.save(payment);

        PaymentAuditLog auditLog = new PaymentAuditLog();

        auditLog.setPayment(payment);
        auditLog.setAction("REFUND");
        auditLog.setOldStatus(oldStatus);
        auditLog.setNewStatus("REFUNDED");
        auditLog.setDetails("Refund reason: " + request.getReason());
        auditLog.setCreatedAt(LocalDateTime.now());

        paymentAuditLogRepository.save(auditLog);

        PaymentResponse response = new PaymentResponse();

        response.setPaymentId(payment.getId());
        response.setOrderId(payment.getOrder().getId());
        response.setAmount(payment.getAmount());
        response.setPaymentMethod(payment.getPaymentMethod());
        response.setPaymentStatus(payment.getPaymentStatus());
        response.setTransactionId(payment.getTransactionId());
        response.setPaymentDate(payment.getPaymentDate());

        return response;
    }

    public java.util.List<PaymentResponse> getAllPayments() {

        java.util.List<Payment> payments = paymentRepository.findAll();

        return payments.stream().map(payment -> {

            PaymentResponse response = new PaymentResponse();

            response.setPaymentId(payment.getId());
            response.setOrderId(payment.getOrder().getId());
            response.setAmount(payment.getAmount());
            response.setPaymentMethod(payment.getPaymentMethod());
            response.setPaymentStatus(payment.getPaymentStatus());
            response.setTransactionId(payment.getTransactionId());
            response.setPaymentDate(payment.getPaymentDate());

            return response;

        }).toList();
    }
}
