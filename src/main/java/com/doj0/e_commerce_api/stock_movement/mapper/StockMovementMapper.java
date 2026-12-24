package com.doj0.e_commerce_api.stock_movement.mapper;

import org.springframework.stereotype.Component;

import com.doj0.e_commerce_api.product.mapper.ProductMapper;
import com.doj0.e_commerce_api.stock_movement.dto.response.StockMovementResponse;
import com.doj0.e_commerce_api.stock_movement.entity.StockMovement;

@Component
public class StockMovementMapper {

    private final ProductMapper productMapper;

    public StockMovementMapper(ProductMapper productMapper) {
        this.productMapper = productMapper;
    }

    public StockMovementResponse toResponse(
        StockMovement stockMovement
    ) {
        if (stockMovement == null) return null;

        StockMovementResponse res = new StockMovementResponse();

        res.setId(stockMovement.getId());
        res.setProduct(productMapper.toReference(stockMovement.getProduct()));
        res.setType(stockMovement.getType());
        res.setQuantity(stockMovement.getQuantity());
        res.setReferenceId(stockMovement.getReferenceId());
        res.setReason(stockMovement.getReason());
        res.setCreatedAt(stockMovement.getCreatedAt());

        return res;
    }
}
