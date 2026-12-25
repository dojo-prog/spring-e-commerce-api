package com.doj0.e_commerce_api.category.repository;

import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.doj0.e_commerce_api.category.entity.Category;

import jakarta.persistence.LockModeType;

public interface CategoryRepository 
    extends JpaRepository<Category, UUID>,
    JpaSpecificationExecutor<Category> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
        SELECT c
        FROM Category c
        WHERE c.id = :id
    """)
    Optional<Category> findByIdForUpdate(
        @Param("id") UUID id
    );

    @Query("""
        SELECT c
        FROM Category c
        WHERE c.id = :id
            AND c.active = true
    """)
    Optional<Category> findByIdAndIsActive(
        @Param("id") UUID id
    );

    boolean existsByNameIgnoreCase(String name); 
}
