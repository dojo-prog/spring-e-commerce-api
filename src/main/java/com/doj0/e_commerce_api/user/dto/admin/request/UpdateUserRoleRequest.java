package com.doj0.e_commerce_api.user.dto.admin.request;

import com.doj0.e_commerce_api.user.enums.Role;

import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class UpdateUserRoleRequest {

    @NotNull(message = "User role is required")
    private Role role;
}
