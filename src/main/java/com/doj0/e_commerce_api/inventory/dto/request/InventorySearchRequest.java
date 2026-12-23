package com.doj0.e_commerce_api.inventory.dto.request;

import com.doj0.e_commerce_api.common.dto.request.PaginatedSearch;
import com.doj0.e_commerce_api.inventory.enums.InventorySortField;
import jakarta.validation.constraints.Min;
import java.util.UUID;

import org.springframework.data.domain.Sort;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class InventorySearchRequest extends PaginatedSearch {

    private UUID productId;

    @Min(value = 0, message = "Minimum quantity on hand must not be negative")
    private Integer minQuantityOnHand;

    @Min(value = 0, message = "Maximum quantity on hand must not be negative")
    private Integer maxQuantityOnHand;

    @Min(value = 0, message = "Minimum reserved quantity must not be negative")
    private Integer minReservedQuantity;

    @Min(value = 0, message = "Maximum reserved quantity must not be negative")
    private Integer maxReservedQuantity;

    private InventorySortField sortBy = InventorySortField.UPDATED_AT;

    private Sort.Direction direction = Sort.Direction.DESC;
}
