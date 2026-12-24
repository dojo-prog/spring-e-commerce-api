package com.doj0.e_commerce_api.order.repository;

import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.doj0.e_commerce_api.order.entity.Order;

import jakarta.persistence.LockModeType;

public interface OrderRepository 
    extends JpaRepository<Order, UUID>,
    JpaSpecificationExecutor<Order> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
        SELECT o
        FROM Order o 
        WHERE o.id = :id
    """) 
    Optional<Order> findByIdForUpdate(
        @Param("id") UUID id
    );
}
