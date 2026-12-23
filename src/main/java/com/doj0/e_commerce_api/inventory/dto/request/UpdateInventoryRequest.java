package com.doj0.e_commerce_api.inventory.dto.request;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class UpdateInventoryRequest {

    @NotNull(message = "Quantity on hand is required")
    @Min(value = 0, message = "Quantity on hand must not be negative")
    private Integer quantityOnHand;

    @NotNull(message = "Reserved quantity is required")
    @Min(value = 0, message = "Reserved quantity must not be negative")
    private Integer reservedQuantity;
}
