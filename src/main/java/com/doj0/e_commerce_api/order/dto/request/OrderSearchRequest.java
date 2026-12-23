package com.doj0.e_commerce_api.order.dto.request;

import com.doj0.e_commerce_api.common.dto.request.PaginatedSearch;
import com.doj0.e_commerce_api.order.enums.OrderSortField;
import com.doj0.e_commerce_api.order.enums.OrderStatus;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

import org.springframework.data.domain.Sort;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class OrderSearchRequest extends PaginatedSearch {

    @Size(max = 50, message = "Order number must not exceed 50 characters")
    private String orderNumber;

    private UUID userId;

    private OrderStatus status;

    @DecimalMin(value = "0.00", message = "Minimum total amount must not be negative")
    private BigDecimal minTotalAmount;

    @DecimalMin(value = "0.00", message = "Maximum total amount must not be negative")
    private BigDecimal maxTotalAmount;

    private Instant createdFrom;

    private Instant createdTo;

    private OrderSortField sortBy = OrderSortField.CREATED_AT;

    private Sort.Direction direction = Sort.Direction.DESC;
}
