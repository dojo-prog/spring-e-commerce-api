package com.doj0.e_commerce_api.product.controller;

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

import com.doj0.e_commerce_api.common.dto.response.ApiResponse;
import com.doj0.e_commerce_api.product.dto.request.CreateProductRequest;
import com.doj0.e_commerce_api.product.dto.request.ProductSearchRequest;
import com.doj0.e_commerce_api.product.dto.request.UpdateProductRequest;
import com.doj0.e_commerce_api.product.dto.response.ProductResponse;
import com.doj0.e_commerce_api.product.entity.Product;
import com.doj0.e_commerce_api.product.mapper.ProductMapper;
import com.doj0.e_commerce_api.product.service.AdminProductService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/v1/admin/products")
@PreAuthorize("hasRole('ADMIN')")
@RequiredArgsConstructor
public class AdminProductController {

    private final AdminProductService adminProductService;
    private final ProductMapper productMapper;

    @GetMapping
    public ResponseEntity<ApiResponse<Page<ProductResponse>>> getProducts(
        @Valid @ModelAttribute ProductSearchRequest req
    ) {
        Page<ProductResponse> response = adminProductService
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
        Product product = adminProductService.getProductById(id);

        return ResponseEntity.ok(
            ApiResponse.success(
                "Product retrieved successfully",
                productMapper.toResponse(product)
            )
        );
    }

    @PostMapping
    public ResponseEntity<ApiResponse<ProductResponse>> createProduct(
        @Valid @RequestBody CreateProductRequest req
    ) {
        Product product = adminProductService.createProduct(req);

        return ResponseEntity.status(HttpStatus.CREATED).body(
            ApiResponse.success(
                "Product created successfully",
                productMapper.toResponse(product)
            )
        );
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<ProductResponse>> updateProduct(
        @PathVariable UUID id,
        @Valid @RequestBody UpdateProductRequest req
    ) {
        Product product = adminProductService.updateProduct(id, req);

        return ResponseEntity.ok(
            ApiResponse.success(
                "Product updated successfully",
                productMapper.toResponse(product)
            )
        );
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteProduct(
        @PathVariable UUID id
    ) {
        adminProductService.deleteProduct(id);

        return ResponseEntity.ok(
            ApiResponse.<Void>success("Product deleted successfully")
        );
    }
}
