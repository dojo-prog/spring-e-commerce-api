package com.doj0.e_commerce_api.address.repository;

import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.doj0.e_commerce_api.address.entity.Address;

public interface AddressRepository 
    extends JpaRepository<Address, UUID>,
    JpaSpecificationExecutor<Address> {

    Optional<Address> findByIdAndUserId(UUID addressId, UUID userId);

    @Query("""
        SELECT a
        FROM Address a 
        WHERE a.user.id = :userId
            AND a.defaultAddress = true
    """)
    Optional<Address> findUserDefaultAddress(
        @Param("userId") UUID userId
    );
}
