package com.doj0.e_commerce_api.cart_item.repository;

import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import com.doj0.e_commerce_api.cart_item.entity.CartItem;

public interface CartItemRepository 
    extends JpaRepository<CartItem, UUID>,
    JpaSpecificationExecutor<CartItem> {

    Optional<CartItem> findByCartIdAndProductId(UUID cartId, UUID productId);

    Optional<CartItem> findByIdAndCartId(UUID itemId, UUID cartId);
}
    