package com.doj0.e_commerce_api.cart_item.specification;

import java.util.Locale;

import org.springframework.data.jpa.domain.Specification;

import com.doj0.e_commerce_api.cart_item.entity.CartItem;
import com.doj0.e_commerce_api.product.entity.Product;

import jakarta.persistence.criteria.Join;

public class CartItemSpecification {

    public static Specification<CartItem> hasKeyword(String keyword) {
        return (root, query, cb) -> {
            if (keyword == null || keyword.isBlank()) {
                return cb.conjunction();
            }

            String pattern = "%" + keyword.trim().toLowerCase(Locale.ROOT) + "%";
            Join<CartItem, Product> product = root.join("product");

            return cb.or(
                cb.like(cb.lower(product.get("name")), pattern),
                cb.like(cb.lower(product.get("sku")), pattern)
            );
        };
    }

    public static Specification<CartItem> minQuantity(Integer minQuantity) {
        return (root, query, cb) ->
            cb.greaterThanOrEqualTo(root.get("quantity"), minQuantity);
    }

    public static Specification<CartItem> maxQuantity(Integer maxQuantity) {
        return (root, query, cb) ->
            cb.lessThanOrEqualTo(root.get("quantity"), maxQuantity);
    }
}
