package com.doj0.e_commerce_api.product.controller;

import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.doj0.e_commerce_api.common.dto.response.ApiResponse;
import com.doj0.e_commerce_api.product.dto.request.ProductSearchRequest;
import com.doj0.e_commerce_api.product.dto.response.ProductResponse;
import com.doj0.e_commerce_api.product.entity.Product;
import com.doj0.e_commerce_api.product.mapper.ProductMapper;
import com.doj0.e_commerce_api.product.service.ProductService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/v1/products")
@RequiredArgsConstructor
public class ProductController {

    private final ProductService productService;
    private final ProductMapper productMapper;

    @GetMapping
    public ResponseEntity<ApiResponse<Page<ProductResponse>>> getProducts(
        @Valid @ModelAttribute ProductSearchRequest req
    ) {
        Page<ProductResponse> response = productService
            .getProducts(req)
            .map(productMapper::toResponse);

        return ResponseEntity.ok(
            ApiResponse.success(
                "Products retrieved successfully",
                response
            )
        );
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<ProductResponse>> getProductById(
        @PathVariable UUID id
    ) {
        Product product = productService.getProductById(id);

        return ResponseEntity.ok(
            ApiResponse.success(
                "Product retrieved successfully",
                productMapper.toResponse(product)
            )
        );
    }
}
