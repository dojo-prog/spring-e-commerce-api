package com.doj0.e_commerce_api.address.dto.request;

import org.springframework.data.domain.Sort;

import com.doj0.e_commerce_api.address.enums.AddressSortField;
import com.doj0.e_commerce_api.common.dto.request.PaginatedSearch;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class AddressSearchRequest extends PaginatedSearch {

    private String keyword;

    private AddressSortField sortBy = AddressSortField.CREATED_AT;

    private Sort.Direction direction = Sort.Direction.DESC;
}
