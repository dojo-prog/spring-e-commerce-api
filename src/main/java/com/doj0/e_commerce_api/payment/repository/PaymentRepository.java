package com.doj0.e_commerce_api.payment.repository;

import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.doj0.e_commerce_api.payment.entity.Payment;

import jakarta.persistence.LockModeType;

public interface PaymentRepository 
    extends JpaRepository<Payment, UUID>,
    JpaSpecificationExecutor<Payment> {

    Optional<Payment> findByOrderId(UUID orderId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
        SELECT p
        FROM Payment p
        WHERE p.id = :id
    """)
    Optional<Payment> findByIdForUpdate(
        @Param("id") UUID id
    );

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
        SELECT p
        FROM Payment p
        WHERE p.order.id = :orderId
    """)
    Optional<Payment> findByOrderIdForUpdate(
        @Param("orderId") UUID orderId
    );
}
