package com.doj0.e_commerce_api.address.repository;

import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import com.doj0.e_commerce_api.address.entity.Address;

public interface AddressRepository 
    extends JpaRepository<Address, UUID>,
    JpaSpecificationExecutor<Address> {

}
