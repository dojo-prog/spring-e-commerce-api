package com.doj0.e_commerce_api.user.specification;

import java.util.Locale;

import org.springframework.data.jpa.domain.Specification;

import com.doj0.e_commerce_api.user.entity.User;
import com.doj0.e_commerce_api.user.enums.Role;

public class UserSpecification {

    public static Specification<User> hasKeyword(String keyword) {
        return (root, query, cb) -> {
            if (keyword == null || keyword.isBlank()) {
                return cb.conjunction();
            }

            String pattern = "%" + keyword.trim().toLowerCase(Locale.ROOT) + "%";

            return cb.or(
                cb.like(cb.lower(root.get("email")), pattern),
                cb.like(cb.lower(root.get("firstName")), pattern),
                cb.like(cb.lower(root.get("lastName")), pattern)
            );
        };
    }

    public static Specification<User> hasRole(Role role) {
        return (root, query, cb) -> 
            cb.equal(root.get("role"), role);
    }

    public static Specification<User> enabled(boolean enabled) {
        return (root, query, cb) -> cb.equal(root.get("enabled"), enabled);
    }
}
