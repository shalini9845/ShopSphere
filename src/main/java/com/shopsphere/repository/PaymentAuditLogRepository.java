package com.shopsphere.repository;

import com.shopsphere.entity.PaymentAuditLog;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PaymentAuditLogRepository
        extends JpaRepository<PaymentAuditLog, Long> {

    List<PaymentAuditLog> findByPaymentId(Long paymentId);
}
