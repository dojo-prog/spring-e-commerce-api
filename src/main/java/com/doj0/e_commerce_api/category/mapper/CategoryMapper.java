package com.doj0.e_commerce_api.category.mapper;

import org.springframework.stereotype.Component;

import com.doj0.e_commerce_api.category.dto.request.CreateCategoryRequest;
import com.doj0.e_commerce_api.category.dto.request.UpdateCategoryRequest;
import com.doj0.e_commerce_api.category.dto.response.CategoryReference;
import com.doj0.e_commerce_api.category.dto.response.CategoryResponse;
import com.doj0.e_commerce_api.category.entity.Category;

@Component
public class CategoryMapper {

    public Category toEntity(
        CreateCategoryRequest dto
    ) {
        Category category = new Category();

        category.setName(dto.getName() != null ? dto.getName().trim() : null);
        category.setDescription(dto.getDescription());

        if (dto.getActive() != null) {
            category.setActive(dto.getActive());
        }

        return category;
    }

    public void updateEntity(
        UpdateCategoryRequest dto,
        Category category
    ) {
        category.setName(dto.getName() != null ? dto.getName().trim() : null);
        category.setDescription(dto.getDescription());
        category.setActive(dto.getActive());
    }

    public CategoryResponse toResponse(
        Category category
    ) {
        if (category == null) return null;

        CategoryResponse res = new CategoryResponse();

        res.setId(category.getId());
        res.setName(category.getName());
        res.setDescription(category.getDescription());
        res.setActive(category.isActive());
        res.setCreatedAt(category.getCreatedAt());
        res.setUpdatedAt(category.getUpdatedAt());

        return res; 
    }

    public CategoryReference toReference(
        Category category
    ) {
        if (category == null) return null;

        CategoryReference ref = new CategoryReference();

        ref.setId(category.getId());
        ref.setName(category.getName());

        return ref; 
    }
}
