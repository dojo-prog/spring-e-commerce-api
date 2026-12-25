package com.doj0.e_commerce_api.category.service;

import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import com.doj0.e_commerce_api.category.dto.request.CategorySearchRequest;
import com.doj0.e_commerce_api.category.entity.Category;
import com.doj0.e_commerce_api.category.repository.CategoryRepository;
import com.doj0.e_commerce_api.category.specification.CategorySpecification;
import com.doj0.e_commerce_api.common.exception.custom.category.CategoryNotFoundException;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class CategoryService {

    private final CategoryRepository categoryRepository;

    public Page<Category> getCategories(
        CategorySearchRequest req
    ) {
        Specification<Category> spec = 
            (root, query, cb) -> cb.equal(root.get("active"), true); 

        if (req.getKeyword() != null) {
            spec = spec.and(
                CategorySpecification.hasKeyword(req.getKeyword())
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

        return categoryRepository.findAll(spec, pageable);
    }

    public Category getCategoryById(
        UUID id
    ) {
        return categoryRepository
            .findByIdAndIsActive(id)
            .orElseThrow(() -> 
                new CategoryNotFoundException(
                    "Category not found"
                )
            );
    }
}
