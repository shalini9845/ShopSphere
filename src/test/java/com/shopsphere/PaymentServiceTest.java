package com.shopsphere;

import com.shopsphere.service.PaymentService;
import com.shopsphere.repository.PaymentRepository;
import com.shopsphere.repository.UserRepository;
import com.shopsphere.repository.OrderRepository;
import com.shopsphere.repository.PaymentAuditLogRepository;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import com.shopsphere.entity.User;
import com.shopsphere.entity.Order;
import com.shopsphere.entity.Payment;
import com.shopsphere.dto.PaymentRequest;
import com.shopsphere.dto.PaymentResponse;

import java.math.BigDecimal;
import java.util.Optional;

import org.springframework.web.server.ResponseStatusException;
import com.shopsphere.dto.RefundRequest;

@ExtendWith(MockitoExtension.class)
class PaymentServiceTest {

    @Mock
    private PaymentRepository paymentRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private OrderRepository orderRepository;

    @Mock
    private PaymentAuditLogRepository paymentAuditLogRepository;

    @InjectMocks
    private PaymentService paymentService;

    @Test
    void testMakePaymentSuccess() {

        User user = new User();
        user.setId(1L);
        user.setEmail("test@example.com");

        Order order = new Order();
        order.setId(101L);
        order.setUser(user);
        order.setTotalAmount(new BigDecimal("40000"));
        order.setOrderStatus("PLACED");

        PaymentRequest request = new PaymentRequest();
        request.setOrderId(101L);
        request.setAmount(new BigDecimal("40000"));
        request.setPaymentMethod("UPI");
        request.setSimulateFailure(false);

        when(userRepository.findByEmail("test@example.com"))
                .thenReturn(Optional.of(user));

        when(orderRepository.findByIdAndUserId(101L, 1L))
                .thenReturn(Optional.of(order));

        when(paymentRepository.findByOrderId(101L))
                .thenReturn(Optional.empty());

        when(paymentRepository.save(any(Payment.class)))
                .thenAnswer(invocation -> {
                    Payment payment = invocation.getArgument(0);
                    payment.setId(501L);
                    return payment;
                });

        PaymentResponse response = paymentService.makePayment("test@example.com", request);

        assertNotNull(response);
        assertEquals(501L, response.getPaymentId());
        assertEquals(101L, response.getOrderId());
        assertEquals(new BigDecimal("40000"), response.getAmount());
        assertEquals("UPI", response.getPaymentMethod());
        assertEquals("SUCCESS", response.getPaymentStatus());
        assertNotNull(response.getTransactionId());

        verify(paymentRepository, times(1)).save(any(Payment.class));
        verify(paymentAuditLogRepository, times(1)).save(any());
    }

    @Test
    void testMakePaymentFailed() {

        User user = new User();
        user.setId(1L);
        user.setEmail("test@example.com");

        Order order = new Order();
        order.setId(102L);
        order.setUser(user);
        order.setTotalAmount(new BigDecimal("20000"));
        order.setOrderStatus("PLACED");

        PaymentRequest request = new PaymentRequest();
        request.setOrderId(102L);
        request.setAmount(new BigDecimal("20000"));
        request.setPaymentMethod("UPI");
        request.setSimulateFailure(true);

        when(userRepository.findByEmail("test@example.com"))
                .thenReturn(Optional.of(user));

        when(orderRepository.findByIdAndUserId(102L, 1L))
                .thenReturn(Optional.of(order));

        when(paymentRepository.findByOrderId(102L))
                .thenReturn(Optional.empty());

        when(paymentRepository.save(any(Payment.class)))
                .thenAnswer(invocation -> {
                    Payment payment = invocation.getArgument(0);
                    payment.setId(502L);
                    return payment;
                });

        PaymentResponse response = paymentService.makePayment("test@example.com", request);

        assertNotNull(response);
        assertEquals(502L, response.getPaymentId());
        assertEquals("FAILED", response.getPaymentStatus());

        verify(paymentRepository, times(1)).save(any(Payment.class));
        verify(paymentAuditLogRepository, times(1)).save(any());
    }

    @Test
    void testMakeCODPayment() {

        User user = new User();
        user.setId(1L);
        user.setEmail("test@example.com");

        Order order = new Order();
        order.setId(103L);
        order.setUser(user);
        order.setTotalAmount(new BigDecimal("15000"));
        order.setOrderStatus("PLACED");

        PaymentRequest request = new PaymentRequest();
        request.setOrderId(103L);
        request.setAmount(new BigDecimal("15000"));
        request.setPaymentMethod("COD");
        request.setSimulateFailure(false);

        when(userRepository.findByEmail("test@example.com"))
                .thenReturn(Optional.of(user));

        when(orderRepository.findByIdAndUserId(103L, 1L))
                .thenReturn(Optional.of(order));

        when(paymentRepository.findByOrderId(103L))
                .thenReturn(Optional.empty());

        when(paymentRepository.save(any(Payment.class)))
                .thenAnswer(invocation -> {
                    Payment payment = invocation.getArgument(0);
                    payment.setId(503L);
                    return payment;
                });

        PaymentResponse response = paymentService.makePayment("test@example.com", request);

        assertNotNull(response);
        assertEquals(503L, response.getPaymentId());
        assertEquals("COD", response.getPaymentMethod());
        assertEquals("PENDING", response.getPaymentStatus());

        verify(paymentRepository, times(1)).save(any(Payment.class));
        verify(paymentAuditLogRepository, times(1)).save(any());
    }

    @Test
    void testMakePaymentAmountMismatch() {

        User user = new User();
        user.setId(1L);
        user.setEmail("test@example.com");

        Order order = new Order();
        order.setId(104L);
        order.setUser(user);
        order.setTotalAmount(new BigDecimal("20000"));
        order.setOrderStatus("PLACED");

        PaymentRequest request = new PaymentRequest();
        request.setOrderId(104L);
        request.setAmount(new BigDecimal("15000"));
        request.setPaymentMethod("UPI");
        request.setSimulateFailure(false);

        when(userRepository.findByEmail("test@example.com"))
                .thenReturn(Optional.of(user));

        when(orderRepository.findByIdAndUserId(104L, 1L))
                .thenReturn(Optional.of(order));

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> paymentService.makePayment("test@example.com", request));

        assertEquals(400, exception.getStatusCode().value());

        verify(paymentRepository, never()).save(any(Payment.class));
    }

    @Test
    void testMakePaymentInvalidMethod() {

        User user = new User();
        user.setId(1L);
        user.setEmail("test@example.com");

        Order order = new Order();
        order.setId(105L);
        order.setUser(user);
        order.setTotalAmount(new BigDecimal("10000"));
        order.setOrderStatus("PLACED");

        PaymentRequest request = new PaymentRequest();
        request.setOrderId(105L);
        request.setAmount(new BigDecimal("10000"));
        request.setPaymentMethod("BITCOIN");
        request.setSimulateFailure(false);

        when(userRepository.findByEmail("test@example.com"))
                .thenReturn(Optional.of(user));

        when(orderRepository.findByIdAndUserId(105L, 1L))
                .thenReturn(Optional.of(order));

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> paymentService.makePayment("test@example.com", request));

        assertEquals(400, exception.getStatusCode().value());

        verify(paymentRepository, never()).save(any(Payment.class));
    }

    @Test
    void testDuplicateSuccessfulPayment() {

        User user = new User();
        user.setId(1L);
        user.setEmail("test@example.com");

        Order order = new Order();
        order.setId(106L);
        order.setUser(user);
        order.setTotalAmount(new BigDecimal("12000"));
        order.setOrderStatus("PLACED");

        Payment existingPayment = new Payment();
        existingPayment.setId(506L);
        existingPayment.setOrder(order);
        existingPayment.setPaymentStatus("SUCCESS");

        PaymentRequest request = new PaymentRequest();
        request.setOrderId(106L);
        request.setAmount(new BigDecimal("12000"));
        request.setPaymentMethod("UPI");
        request.setSimulateFailure(false);

        when(userRepository.findByEmail("test@example.com"))
                .thenReturn(Optional.of(user));

        when(orderRepository.findByIdAndUserId(106L, 1L))
                .thenReturn(Optional.of(order));

        when(paymentRepository.findByOrderId(106L))
                .thenReturn(Optional.of(existingPayment));

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> paymentService.makePayment("test@example.com", request));

        assertEquals(409, exception.getStatusCode().value());

        verify(paymentRepository, never()).save(any(Payment.class));
    }

    @Test
    void testGetPaymentHistory() {

        User user = new User();
        user.setId(1L);
        user.setEmail("test@example.com");

        Order order1 = new Order();
        order1.setId(101L);

        Order order2 = new Order();
        order2.setId(102L);

        Payment payment1 = new Payment();
        payment1.setId(501L);
        payment1.setOrder(order1);
        payment1.setPaymentStatus("SUCCESS");
        payment1.setAmount(new BigDecimal("40000"));

        Payment payment2 = new Payment();
        payment2.setId(502L);
        payment2.setOrder(order2);
        payment2.setPaymentStatus("FAILED");
        payment2.setAmount(new BigDecimal("20000"));

        when(userRepository.findByEmail("test@example.com"))
                .thenReturn(Optional.of(user));

        when(paymentRepository.findByUserId(1L))
                .thenReturn(java.util.List.of(payment1, payment2));

        java.util.List<PaymentResponse> history = paymentService.getPaymentHistory("test@example.com");

        assertNotNull(history);
        assertEquals(2, history.size());

        assertEquals("SUCCESS", history.get(0).getPaymentStatus());
        assertEquals("FAILED", history.get(1).getPaymentStatus());

        verify(paymentRepository, times(1)).findByUserId(1L);
    }

    @Test
    void testGetPaymentById() {

        User user = new User();
        user.setId(1L);
        user.setEmail("test@example.com");

        Order order = new Order();
        order.setId(107L);

        Payment payment = new Payment();
        payment.setId(507L);
        payment.setOrder(order);
        payment.setPaymentStatus("SUCCESS");
        payment.setAmount(new BigDecimal("25000"));

        when(userRepository.findByEmail("test@example.com"))
                .thenReturn(Optional.of(user));

        when(paymentRepository.findByIdAndUserId(507L, 1L))
                .thenReturn(Optional.of(payment));

        PaymentResponse response = paymentService.getPaymentById("test@example.com", 507L);

        assertNotNull(response);
        assertEquals(507L, response.getPaymentId());
        assertEquals(107L, response.getOrderId());
        assertEquals("SUCCESS", response.getPaymentStatus());
        assertEquals(new BigDecimal("25000"), response.getAmount());

        verify(paymentRepository, times(1))
                .findByIdAndUserId(507L, 1L);
    }

    @Test
    void testGetPaymentByIdNotFound() {

        User user = new User();
        user.setId(1L);
        user.setEmail("test@example.com");

        when(userRepository.findByEmail("test@example.com"))
                .thenReturn(Optional.of(user));

        when(paymentRepository.findByIdAndUserId(999L, 1L))
                .thenReturn(Optional.empty());

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> paymentService.getPaymentById("test@example.com", 999L));

        assertEquals(404, exception.getStatusCode().value());

        verify(paymentRepository, times(1))
                .findByIdAndUserId(999L, 1L);
    }

    @Test
    void testRefundPaymentSuccess() {

        User user = new User();
        user.setId(1L);
        user.setEmail("test@example.com");

        Order order = new Order();
        order.setId(108L);

        Payment payment = new Payment();
        payment.setId(508L);
        payment.setOrder(order);
        payment.setPaymentStatus("SUCCESS");
        payment.setAmount(new BigDecimal("30000"));

        RefundRequest request = new RefundRequest();
        request.setReason("Product returned");

        when(userRepository.findByEmail("test@example.com"))
                .thenReturn(Optional.of(user));

        when(paymentRepository.findByIdAndUserId(508L, 1L))
                .thenReturn(Optional.of(payment));

        when(paymentRepository.save(any(Payment.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        PaymentResponse response = paymentService.refundPayment("test@example.com", 508L, request);

        assertNotNull(response);
        assertEquals("REFUNDED", response.getPaymentStatus());
        assertEquals(508L, response.getPaymentId());

        verify(paymentRepository, times(1)).save(any(Payment.class));
        verify(paymentAuditLogRepository, times(1)).save(any());
    }

    @Test
    void testRefundFailedPayment() {

        User user = new User();
        user.setId(1L);
        user.setEmail("test@example.com");

        Order order = new Order();
        order.setId(109L);

        Payment payment = new Payment();
        payment.setId(509L);
        payment.setOrder(order);
        payment.setPaymentStatus("FAILED");
        payment.setAmount(new BigDecimal("10000"));

        RefundRequest request = new RefundRequest();
        request.setReason("Product returned");

        when(userRepository.findByEmail("test@example.com"))
                .thenReturn(Optional.of(user));

        when(paymentRepository.findByIdAndUserId(509L, 1L))
                .thenReturn(Optional.of(payment));

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> paymentService.refundPayment(
                        "test@example.com", 509L, request));

        assertEquals(400, exception.getStatusCode().value());

        verify(paymentRepository, never()).save(any(Payment.class));
        verify(paymentAuditLogRepository, never()).save(any());
    }

    @Test
    void testGetAllPayments() {

        Order order1 = new Order();
        order1.setId(110L);

        Order order2 = new Order();
        order2.setId(111L);

        Payment payment1 = new Payment();
        payment1.setId(510L);
        payment1.setOrder(order1);
        payment1.setPaymentStatus("SUCCESS");
        payment1.setAmount(new BigDecimal("50000"));

        Payment payment2 = new Payment();
        payment2.setId(511L);
        payment2.setOrder(order2);
        payment2.setPaymentStatus("FAILED");
        payment2.setAmount(new BigDecimal("15000"));

        when(paymentRepository.findAll())
                .thenReturn(java.util.List.of(payment1, payment2));

        java.util.List<PaymentResponse> payments = paymentService.getAllPayments();

        assertNotNull(payments);
        assertEquals(2, payments.size());

        assertEquals(510L, payments.get(0).getPaymentId());
        assertEquals(511L, payments.get(1).getPaymentId());

        assertEquals("SUCCESS", payments.get(0).getPaymentStatus());
        assertEquals("FAILED", payments.get(1).getPaymentStatus());

        verify(paymentRepository, times(1)).findAll();
    }

}
