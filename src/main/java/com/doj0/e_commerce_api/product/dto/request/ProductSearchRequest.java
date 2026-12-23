package com.doj0.e_commerce_api.product.dto.request;

import com.doj0.e_commerce_api.common.dto.request.PaginatedSearch;
import com.doj0.e_commerce_api.product.enums.ProductSortField;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import java.util.UUID;

import org.springframework.data.domain.Sort;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class ProductSearchRequest extends PaginatedSearch {

    @Size(max = 150, message = "Keyword must not exceed 150 characters")
    private String keyword;

    private UUID categoryId;

    private Boolean active;

    @DecimalMin(value = "0.00", message = "Minimum price must not be negative")
    private BigDecimal minPrice;

    @DecimalMin(value = "0.00", message = "Maximum price must not be negative")
    private BigDecimal maxPrice;

    private ProductSortField sortBy = ProductSortField.CREATED_AT;

    private Sort.Direction direction = Sort.Direction.DESC;
}
