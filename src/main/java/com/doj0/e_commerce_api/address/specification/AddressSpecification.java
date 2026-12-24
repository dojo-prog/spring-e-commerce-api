package com.doj0.e_commerce_api.address.specification;

import java.util.Locale;

import org.springframework.data.jpa.domain.Specification;

import com.doj0.e_commerce_api.address.entity.Address;

public class AddressSpecification {

    public static Specification<Address> hasKeyword(String keyword) {
        return (root, query, cb) -> {
            if (keyword == null || keyword.isBlank()) {
                return cb.conjunction();
            }

            String pattern = "%" + keyword.trim().toLowerCase(Locale.ROOT) + "%";

            return cb.or(
                cb.like(cb.lower(root.get("recipientName")), pattern),
                cb.like(cb.lower(root.get("phoneNumber")), pattern),
                cb.like(cb.lower(root.get("addressLine")), pattern),
                cb.like(cb.lower(root.get("barangay")), pattern),
                cb.like(cb.lower(root.get("city")), pattern),
                cb.like(cb.lower(root.get("province")), pattern),
                cb.like(cb.lower(root.get("postalCode")), pattern)
            );
        };
    }
}
