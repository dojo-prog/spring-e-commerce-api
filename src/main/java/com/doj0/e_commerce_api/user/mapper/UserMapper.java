package com.doj0.e_commerce_api.user.mapper;

import org.springframework.stereotype.Component;

import com.doj0.e_commerce_api.user.dto.admin.request.CreateUserRequest;
import com.doj0.e_commerce_api.user.dto.admin.request.UpdateUserCredentialsRequest;
import com.doj0.e_commerce_api.user.dto.admin.request.UpdateUserDetailsRequest;
import com.doj0.e_commerce_api.user.dto.admin.request.UpdateUserRoleRequest;
import com.doj0.e_commerce_api.user.dto.response.UserReference;
import com.doj0.e_commerce_api.user.dto.response.UserResponse;
import com.doj0.e_commerce_api.user.entity.User;

@Component
public class UserMapper {

    public User toEntity(
        CreateUserRequest dto,
        String encodedPassword
    ) {
        User user = new User();

        user.setEmail(dto.getEmail() != null ? dto.getEmail().trim() : null);
        user.setPassword(encodedPassword);
        user.setFirstName(dto.getFirstName() != null ? dto.getFirstName().trim() : null);
        user.setLastName(dto.getLastName() != null ? dto.getLastName().trim() : null);
        user.setRole(dto.getRole());

        return user;
    }

    public void updateCredentials(
        UpdateUserCredentialsRequest dto,
        User user,
        String encodedPassword
    ) {
        user.setEmail(dto.getEmail() != null ? dto.getEmail().trim() : null);
        user.setPassword(encodedPassword);
    }

    public void updateDetails(
        UpdateUserDetailsRequest dto,
        User user
    ) {
        user.setFirstName(dto.getFirstName() != null ? dto.getFirstName().trim() : null);
        user.setLastName(dto.getLastName() != null ? dto.getLastName().trim() : null);
    }

    public void updateDetails(
        com.doj0.e_commerce_api.user.dto.client.request.UpdateUserDetailsRequest dto,
        User user
    ) {
        user.setFirstName(dto.getFirstName() != null ? dto.getFirstName().trim() : null);
        user.setLastName(dto.getLastName() != null ? dto.getLastName().trim() : null);
    }

    public void updateRole(
        UpdateUserRoleRequest dto,
        User user
    ) {
        user.setRole(dto.getRole());
    }

    public UserResponse toResponse(
        User user
    ) {
        if (user == null) return null;

        UserResponse res = new UserResponse();

        res.setId(user.getId());
        res.setEmail(user.getEmail());
        res.setFirstName(user.getFirstName());
        res.setLastName(user.getLastName());
        res.setRole(user.getRole());
        res.setEnabled(user.isEnabled());
        res.setCreatedAt(user.getCreatedAt());
        res.setUpdatedAt(user.getUpdatedAt());

        return res;
    }

    public UserReference toReference(
        User user
    ) {
        if (user == null) return null;

        UserReference ref = new UserReference();

        ref.setId(user.getId());
        ref.setEmail(user.getEmail());
        ref.setFirstName(user.getFirstName());
        ref.setLastName(user.getLastName());

        return ref;
    }
}
