package com.doj0.e_commerce_api.cart.repository;

import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.doj0.e_commerce_api.cart.entity.Cart;

public interface CartRepository 
    extends JpaRepository<Cart, UUID>  {

}
