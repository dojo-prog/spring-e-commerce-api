package com.doj0.e_commerce_api.product.service;

import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import com.doj0.e_commerce_api.common.exception.custom.product.ProductNotFoundException;
import com.doj0.e_commerce_api.product.dto.request.ProductSearchRequest;
import com.doj0.e_commerce_api.product.entity.Product;
import com.doj0.e_commerce_api.product.repository.ProductRepository;
import com.doj0.e_commerce_api.product.specification.ProductSpecification;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class ProductService {

    private final ProductRepository productRepository;

    public Page<Product> getProducts(
        ProductSearchRequest req
    ) {
        Specification<Product> spec = ProductSpecification.active(true);

        if (req.getKeyword() != null) {
            spec = spec.and(
                ProductSpecification.hasKeyword(req.getKeyword())
            );
        }

        if (req.getCategoryId() != null) {
            spec = spec.and(
                ProductSpecification.hasCategory(req.getCategoryId())
            );
        }

        if (req.getMinPrice() != null) {
            spec = spec.and(
                ProductSpecification.minPrice(req.getMinPrice())
            );
        }

        if (req.getMaxPrice() != null) {
            spec = spec.and(
                ProductSpecification.maxPrice(req.getMaxPrice())
            );
        }

        Pageable pageable = PageRequest.of(
            req.getPage(),
            req.getSize(),
            Sort.by(
                req.getDirection(),
                req.getSortBy().getField()
            )
        );

        return productRepository.findAll(spec, pageable);
    }

    public Product getProductById(UUID id) {
        return productRepository.findByIdAndIsActive(id)
            .orElseThrow(() ->
                new ProductNotFoundException("Product not found")
            );
    }
}
