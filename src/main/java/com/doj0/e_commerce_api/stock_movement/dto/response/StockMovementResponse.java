package com.doj0.e_commerce_api.stock_movement.dto.response;

import com.doj0.e_commerce_api.product.dto.response.ProductReference;
import com.doj0.e_commerce_api.stock_movement.enums.MovementType;
import java.time.Instant;
import java.util.UUID;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class StockMovementResponse {

    private UUID id;

    private ProductReference product;

    private MovementType type;

    private int quantity;

    private String referenceId;

    private String reason;

    private Instant createdAt;
}
