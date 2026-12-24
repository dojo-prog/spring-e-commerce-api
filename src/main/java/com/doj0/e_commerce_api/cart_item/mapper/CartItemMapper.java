package com.doj0.e_commerce_api.cart_item.mapper;

import org.springframework.stereotype.Component;

import com.doj0.e_commerce_api.cart.entity.Cart;
import com.doj0.e_commerce_api.cart.mapper.CartMapper;
import com.doj0.e_commerce_api.cart_item.dto.request.CreateCartItemRequest;
import com.doj0.e_commerce_api.cart_item.dto.request.UpdateCartItemRequest;
import com.doj0.e_commerce_api.cart_item.dto.response.CartItemResponse;
import com.doj0.e_commerce_api.cart_item.entity.CartItem;
import com.doj0.e_commerce_api.product.entity.Product;
import com.doj0.e_commerce_api.product.mapper.ProductMapper;

@Component
public class CartItemMapper {

    private final CartMapper cartMapper;
    private final ProductMapper productMapper;

    public CartItemMapper(CartMapper cartMapper, ProductMapper productMapper) {
        this.cartMapper = cartMapper;
        this.productMapper = productMapper;
    }

    public CartItem toEntity(
        CreateCartItemRequest dto,
        Cart cart,
        Product product
    ) {
        CartItem cartItem = new CartItem();

        cartItem.setCart(cart);
        cartItem.setProduct(product);
        cartItem.setQuantity(dto.getQuantity());

        return cartItem;
    }

    public void updateEntity(
        UpdateCartItemRequest dto,
        CartItem cartItem,
        Product product
    ) {
        cartItem.setProduct(product);
        cartItem.setQuantity(dto.getQuantity());
    }

    public CartItemResponse toResponse(
        CartItem cartItem
    ) {
        if (cartItem == null) return null;

        CartItemResponse res = new CartItemResponse();

        res.setId(cartItem.getId());
        res.setCart(cartMapper.toReference(cartItem.getCart()));
        res.setProduct(productMapper.toReference(cartItem.getProduct()));
        res.setQuantity(cartItem.getQuantity());
        res.setAddedAt(cartItem.getAddedAt());

        return res;
    }
}
