package com.doj0.e_commerce_api.category.controller;

import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.doj0.e_commerce_api.category.dto.request.CategorySearchRequest;
import com.doj0.e_commerce_api.category.dto.request.CreateCategoryRequest;
import com.doj0.e_commerce_api.category.dto.request.UpdateCategoryRequest;
import com.doj0.e_commerce_api.category.dto.response.CategoryResponse;
import com.doj0.e_commerce_api.category.entity.Category;
import com.doj0.e_commerce_api.category.mapper.CategoryMapper;
import com.doj0.e_commerce_api.category.service.AdminCategoryService;
import com.doj0.e_commerce_api.common.dto.response.ApiResponse;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/v1/admin/categories")
@PreAuthorize("hasRole('ADMIN')")
@RequiredArgsConstructor
public class AdminCategoryController {

    private final AdminCategoryService adminCategoryService;
    private final CategoryMapper categoryMapper;

    @GetMapping
    public ResponseEntity<ApiResponse<Page<CategoryResponse>>> getCategories(
        @Valid @ModelAttribute CategorySearchRequest req
    ) {
        Page<CategoryResponse> response = adminCategoryService
            .getCategories(req)
            .map(categoryMapper::toResponse);

        return ResponseEntity.ok(
            ApiResponse.success(
                "Categories retrieved successfully",
                response
            )
        );
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<CategoryResponse>> getCategoryById(
        @PathVariable UUID id
    ) {
        Category category = adminCategoryService.getCategoryById(id);

        return ResponseEntity.ok(
            ApiResponse.success(
                "Category retrieved successfully",
                categoryMapper.toResponse(category)
            )
        );
    }

    @PostMapping
    public ResponseEntity<ApiResponse<CategoryResponse>> createCategory(
        @Valid @RequestBody CreateCategoryRequest req
    ) {
        Category category = adminCategoryService.createCategory(req);

        return ResponseEntity.status(HttpStatus.CREATED).body(
            ApiResponse.success(
                "Category created successfully",
                categoryMapper.toResponse(category)
            )
        );
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<CategoryResponse>> updateCategory(
        @PathVariable UUID id,
        @Valid @RequestBody UpdateCategoryRequest req
    ) {
        Category category = adminCategoryService.updateCategory(id, req);

        return ResponseEntity.ok(
            ApiResponse.success(
                "Category updated successfully",
                categoryMapper.toResponse(category)
            )
        );
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteCategory(
        @PathVariable UUID id
    ) {
        adminCategoryService.deleteCategory(id);

        return ResponseEntity.ok(
            ApiResponse.<Void>success("Category deleted successfully")
        );
    }
}
