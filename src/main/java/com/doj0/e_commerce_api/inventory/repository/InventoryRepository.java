package com.doj0.e_commerce_api.inventory.repository;

import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.doj0.e_commerce_api.inventory.entity.Inventory;

import jakarta.persistence.LockModeType;

public interface InventoryRepository 
    extends JpaRepository<Inventory, UUID>,
    JpaSpecificationExecutor<Inventory> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
        SELECT inv 
        FROM Inventory inv 
        WHERE inv.id = :id
    """)
    Optional<Inventory> findByIdForUpdate(
        @Param("id") UUID id
    );

    boolean existsByProductId(UUID productId);
}
