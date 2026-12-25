package com.doj0.e_commerce_api.user.dto.admin.request;

import org.springframework.data.domain.Sort;

import com.doj0.e_commerce_api.common.dto.request.PaginatedSearch;
import com.doj0.e_commerce_api.user.enums.Role;
import com.doj0.e_commerce_api.user.enums.UserSortFields;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class UserSearchRequest 
    extends PaginatedSearch {

    private String keyword; 

    private Role role; 

    private Boolean enabled; 

    private UserSortFields sortFields = UserSortFields.CREATED_AT; 

    private Sort.Direction direction = Sort.Direction.DESC;

}
