package com.doj0.e_commerce_api.stock_movement.dto.request;

import com.doj0.e_commerce_api.common.dto.request.PaginatedSearch;
import com.doj0.e_commerce_api.stock_movement.enums.MovementType;
import com.doj0.e_commerce_api.stock_movement.enums.StockMovementSortField;
import jakarta.validation.constraints.Size;
import java.time.Instant;
import java.util.UUID;

import org.springframework.data.domain.Sort;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class StockMovementSearchRequest extends PaginatedSearch {

    private UUID productId;

    private MovementType type;

    @Size(max = 255, message = "Reference ID must not exceed 255 characters")
    private String referenceId;

    private Instant createdFrom;

    private Instant createdTo;

    private StockMovementSortField sortBy = StockMovementSortField.CREATED_AT;

    private Sort.Direction direction = Sort.Direction.DESC;
}
