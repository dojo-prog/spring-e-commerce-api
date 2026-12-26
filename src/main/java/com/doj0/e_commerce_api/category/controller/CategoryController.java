package com.doj0.e_commerce_api.category.controller;

import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.doj0.e_commerce_api.category.dto.request.CategorySearchRequest;
import com.doj0.e_commerce_api.category.dto.response.CategoryResponse;
import com.doj0.e_commerce_api.category.entity.Category;
import com.doj0.e_commerce_api.category.mapper.CategoryMapper;
import com.doj0.e_commerce_api.category.service.CategoryService;
import com.doj0.e_commerce_api.common.dto.response.ApiResponse;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/v1/categories")
@RequiredArgsConstructor
public class CategoryController {

    private final CategoryService categoryService;
    private final CategoryMapper categoryMapper;

    @GetMapping
    public ResponseEntity<ApiResponse<Page<CategoryResponse>>> getCategories(
        @Valid @ModelAttribute CategorySearchRequest req
    ) {
        Page<CategoryResponse> response = categoryService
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
        Category category = categoryService.getCategoryById(id);

        return ResponseEntity.ok(
            ApiResponse.success(
                "Category retrieved successfully",
                categoryMapper.toResponse(category)
            )
        );
    }
}
