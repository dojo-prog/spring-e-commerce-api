package com.doj0.e_commerce_api.cart_item.dto.request;

import jakarta.validation.constraints.Min;

import org.springframework.data.domain.Sort;

import com.doj0.e_commerce_api.cart_item.enums.CartItemSortField;
import com.doj0.e_commerce_api.common.dto.request.PaginatedSearch;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class CartItemSearchRequest extends PaginatedSearch {

    private String keyword; 

    @Min(value = 0, message = "Minimum quantity must not be negative")
    private Integer minQuantity;

    @Min(value = 0, message = "Maximum quantity must not be negative")
    private Integer maxQuantity;

    private CartItemSortField sortBy = CartItemSortField.CREATED_AT;

    private Sort.Direction direction = Sort.Direction.DESC; 
}
