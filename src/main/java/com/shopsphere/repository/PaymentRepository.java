package com.shopsphere.repository;

import com.shopsphere.entity.Payment;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface PaymentRepository extends JpaRepository<Payment, Long> {

    List<Payment> findByUserId(Long userId);

    Optional<Payment> findByIdAndUserId(Long paymentId, Long userId);

    Optional<Payment> findByOrderId(Long orderId);

    boolean existsByOrderIdAndPaymentStatus(
            Long orderId, String paymentStatus);

    long countByPaymentStatus(String paymentStatus);

    @org.springframework.data.jpa.repository.Query("SELECT COALESCE(SUM(p.amount), 0) FROM Payment p WHERE p.paymentStatus = :status")
    java.math.BigDecimal getTotalAmountByPaymentStatus(
            @org.springframework.data.repository.query.Param("status") String status);
}
