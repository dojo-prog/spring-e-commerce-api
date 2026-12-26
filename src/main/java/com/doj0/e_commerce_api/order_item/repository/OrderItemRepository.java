package com.doj0.e_commerce_api.order_item.repository;

import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import com.doj0.e_commerce_api.order_item.entity.OrderItem;

public interface OrderItemRepository 
    extends JpaRepository<OrderItem, UUID>,
    JpaSpecificationExecutor<OrderItem> {

    List<OrderItem> findByOrderId(UUID orderId);
}
