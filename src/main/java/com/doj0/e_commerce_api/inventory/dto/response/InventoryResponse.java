package com.doj0.e_commerce_api.inventory.dto.response;

import com.doj0.e_commerce_api.product.dto.response.ProductReference;
import java.time.Instant;
import java.util.UUID;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class InventoryResponse {

    private UUID id;

    private ProductReference product;

    private int quantityOnHand;

    private int reservedQuantity;

    private Instant updatedAt;
}
