package com.doj0.e_commerce_api.category.service;

import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import com.doj0.e_commerce_api.category.dto.request.CategorySearchRequest;
import com.doj0.e_commerce_api.category.dto.request.CreateCategoryRequest;
import com.doj0.e_commerce_api.category.dto.request.UpdateCategoryRequest;
import com.doj0.e_commerce_api.category.entity.Category;
import com.doj0.e_commerce_api.category.mapper.CategoryMapper;
import com.doj0.e_commerce_api.category.repository.CategoryRepository;
import com.doj0.e_commerce_api.category.specification.CategorySpecification;
import com.doj0.e_commerce_api.common.exception.custom.category.CategoryAlreadyExistsException;
import com.doj0.e_commerce_api.common.exception.custom.category.CategoryInUseException;
import com.doj0.e_commerce_api.common.exception.custom.category.CategoryNotFoundException;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class AdminCategoryService {

    private final CategoryRepository categoryRepository;

    private final CategoryMapper categoryMapper;

    public Page<Category> getCategories(
        CategorySearchRequest req
    ) {
        Specification<Category> spec =
            (root, query, cb) -> cb.conjunction();

        if (req.getKeyword() != null) {
            spec = spec.and(
                CategorySpecification.hasKeyword(req.getKeyword())
            );
        }

        if (req.getActive() != null) {
            spec = spec.and(
                CategorySpecification.active(req.getActive())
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

    public Category getCategoryById(UUID id) {
        return categoryRepository.findById(id)
            .orElseThrow(() ->
                new CategoryNotFoundException("Category not found")
            );
    }

    @Transactional
    public Category createCategory(
        CreateCategoryRequest req
    ) {
        String name = req.getName().trim();

        if (categoryRepository.existsByNameIgnoreCase(name)) {
            throw new CategoryAlreadyExistsException(
                "Category already exists"
            );
        }

        Category category = categoryMapper.toEntity(req);

        return categoryRepository.save(category);
    }

    @Transactional
    public Category updateCategory(
        UUID id,
        UpdateCategoryRequest req
    ) {
        Category category = categoryRepository.findByIdForUpdate(id)
            .orElseThrow(() ->
                new CategoryNotFoundException("Category not found")
            );

        String name = req.getName().trim();

        if (!category.getName().equalsIgnoreCase(name) &&
            categoryRepository.existsByNameIgnoreCase(name)
        ) {
            throw new CategoryAlreadyExistsException(
                "Category already exists"
            );
        }

        categoryMapper.updateEntity(req, category);

        return category;
    }

    @Transactional
    public void deleteCategory(UUID id) {
        Category category = categoryRepository.findByIdForUpdate(id)
            .orElseThrow(() ->
                new CategoryNotFoundException("Category not found")
            );

        if (!category.getProducts().isEmpty()) {
            throw new CategoryInUseException(
                "Category is in use and cannot be deleted"
            );
        }

        categoryRepository.delete(category);
    }
}
