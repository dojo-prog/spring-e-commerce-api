package com.doj0.e_commerce_api.category.dto.request;

import jakarta.validation.constraints.Size;

import org.springframework.data.domain.Sort;

import com.doj0.e_commerce_api.category.enums.CategorySortField;
import com.doj0.e_commerce_api.common.dto.request.PaginatedSearch;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class CategorySearchRequest extends PaginatedSearch {

    @Size(max = 150, message = "Keyword must not exceed 150 characters")
    private String keyword;

    private Boolean active;

    private CategorySortField sortBy = CategorySortField.CREATED_AT;

    private Sort.Direction direction = Sort.Direction.DESC;
}
