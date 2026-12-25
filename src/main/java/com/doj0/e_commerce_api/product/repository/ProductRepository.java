package com.doj0.e_commerce_api.product.repository;

import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.doj0.e_commerce_api.product.entity.Product;

import jakarta.persistence.LockModeType;

public interface ProductRepository 
    extends JpaRepository<Product, UUID>,
    JpaSpecificationExecutor<Product> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
        SELECT p 
        FROM Product p 
        WHERE p.id = :id
    """)
    Optional<Product> findByIdForUpdate(
        @Param("id") UUID id
    );

    @Query("""
        SELECT p
        FROM Product p
        WHERE p.id = :id
            AND p.active = true
    """)
    Optional<Product> findByIdAndIsActive(
        @Param("id") UUID id
    );
    
    boolean existsBySku(String sku);

    boolean existsByNameAndCategoryId(String name, UUID catgoryId);
}
