package com.doj0.e_commerce_api.cart.mapper;

import org.springframework.stereotype.Component;

import com.doj0.e_commerce_api.cart.dto.response.CartReference;
import com.doj0.e_commerce_api.cart.entity.Cart;

@Component
public class CartMapper {

    public CartReference toReference(
        Cart cart
    ) {
        if (cart == null) return null;

        CartReference ref = new CartReference();

        ref.setId(cart.getId());

        return ref;
    }
}
