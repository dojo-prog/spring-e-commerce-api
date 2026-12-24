package com.doj0.e_commerce_api.stock_movement.repository;

import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import com.doj0.e_commerce_api.stock_movement.entity.StockMovement;

public interface StockMovementRepository 
    extends JpaRepository<StockMovement, UUID>,
    JpaSpecificationExecutor<StockMovement> {

}
