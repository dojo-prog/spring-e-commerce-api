package com.doj0.e_commerce_api.category.specification;

import java.util.Locale;

import org.springframework.data.jpa.domain.Specification;

import com.doj0.e_commerce_api.category.entity.Category;

public class CategorySpecification {

    public static Specification<Category> hasKeyword(String keyword) {
        return (root, query, cb) -> {
            if (keyword == null || keyword.isBlank()) {
                return cb.conjunction();
            }

            String pattern = "%" + keyword.trim().toLowerCase(Locale.ROOT) + "%";

            return cb.or(
                cb.like(cb.lower(root.get("name")), pattern),
                cb.like(cb.lower(root.get("description")), pattern)
            );
        };
    }

    public static Specification<Category> active(boolean isActive) {
        return (root, query, cb) ->
            cb.equal(root.get("active"), isActive);
    }
}
