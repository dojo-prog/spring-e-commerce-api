package com.doj0.e_commerce_api.user.controller;

import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.doj0.e_commerce_api.common.dto.response.ApiResponse;
import com.doj0.e_commerce_api.user.dto.admin.request.CreateUserRequest;
import com.doj0.e_commerce_api.user.dto.admin.request.UpdateUserCredentialsRequest;
import com.doj0.e_commerce_api.user.dto.admin.request.UpdateUserDetailsRequest;
import com.doj0.e_commerce_api.user.dto.admin.request.UpdateUserRoleRequest;
import com.doj0.e_commerce_api.user.dto.admin.request.UserSearchRequest;
import com.doj0.e_commerce_api.user.dto.response.UserResponse;
import com.doj0.e_commerce_api.user.entity.User;
import com.doj0.e_commerce_api.user.mapper.UserMapper;
import com.doj0.e_commerce_api.user.service.AdminUserService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/v1/admin/users")
@PreAuthorize("hasRole('ADMIN')")
@RequiredArgsConstructor
public class AdminUserController {

    private final AdminUserService adminUserService;
    private final UserMapper userMapper;

    @GetMapping
    public ResponseEntity<ApiResponse<Page<UserResponse>>> getUsers(
        @Valid @ModelAttribute UserSearchRequest req
    ) {
        Page<UserResponse> response = adminUserService
            .getUsers(req)
            .map(userMapper::toResponse);

        return ResponseEntity.ok(
            ApiResponse.success(
                "Users retrieved successfully",
                response
            )
        );
    }

    @GetMapping("/customers")
    public ResponseEntity<ApiResponse<Page<UserResponse>>> getCustomers(
        @Valid @ModelAttribute UserSearchRequest req
    ) {
        Page<UserResponse> response = adminUserService
            .getCustomers(req)
            .map(userMapper::toResponse);

        return ResponseEntity.ok(
            ApiResponse.success(
                "Customers retrieved successfully",
                response
            )
        );
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<UserResponse>> getUserById(
        @PathVariable UUID id
    ) {
        User user = adminUserService.getUserById(id);

        return ResponseEntity.ok(
            ApiResponse.success(
                "User retrieved successfully",
                userMapper.toResponse(user)
            )
        );
    }

    @PostMapping
    public ResponseEntity<ApiResponse<UserResponse>> createUser(
        @Valid @RequestBody CreateUserRequest req
    ) {
        User user = adminUserService.createUser(req);

        return ResponseEntity.status(HttpStatus.CREATED).body(
            ApiResponse.success(
                "User created successfully",
                userMapper.toResponse(user)
            )
        );
    }

    @PatchMapping("/me")
    public ResponseEntity<ApiResponse<UserResponse>> updateCurrentUserDetails(
        Authentication authentication,
        @Valid @RequestBody UpdateUserDetailsRequest req
    ) {
        User user = adminUserService.updateUserDetails(
            authentication,
            req
        );

        return ResponseEntity.ok(
            ApiResponse.success(
                "User details updated successfully",
                userMapper.toResponse(user)
            )
        );
    }

    @PutMapping("/{id}/credentials")
    public ResponseEntity<ApiResponse<UserResponse>> updateUserCredentials(
        @PathVariable UUID id,
        @Valid @RequestBody UpdateUserCredentialsRequest req
    ) {
        User user = adminUserService.updateUserCredentials(id, req);

        return ResponseEntity.ok(
            ApiResponse.success(
                "User credentials updated successfully",
                userMapper.toResponse(user)
            )
        );
    }

    @PatchMapping("/{id}/role")
    public ResponseEntity<ApiResponse<UserResponse>> updateUserRole(
        @PathVariable UUID id,
        @Valid @RequestBody UpdateUserRoleRequest req
    ) {
        User user = adminUserService.updateUserRole(id, req);

        return ResponseEntity.ok(
            ApiResponse.success(
                "User role updated successfully",
                userMapper.toResponse(user)
            )
        );
    }

    @PatchMapping("/{id}/deactivate")
    public ResponseEntity<ApiResponse<UserResponse>> deactivateUser(
        @PathVariable UUID id
    ) {
        User user = adminUserService.deactivateUser(id);

        return ResponseEntity.ok(
            ApiResponse.success(
                "User deactivated successfully",
                userMapper.toResponse(user)
            )
        );
    }

    @PatchMapping("/{id}/activate")
    public ResponseEntity<ApiResponse<UserResponse>> activateUser(
        @PathVariable UUID id
    ) {
        User user = adminUserService.activetUser(id);

        return ResponseEntity.ok(
            ApiResponse.success(
                "User activated successfully",
                userMapper.toResponse(user)
            )
        );
    }
}
