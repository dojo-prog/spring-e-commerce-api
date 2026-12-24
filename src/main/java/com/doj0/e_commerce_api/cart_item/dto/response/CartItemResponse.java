package com.doj0.e_commerce_api.cart_item.dto.response;

import com.doj0.e_commerce_api.cart.dto.response.CartReference;
import com.doj0.e_commerce_api.product.dto.response.ProductReference;
import java.time.Instant;
import java.util.UUID;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class CartItemResponse {

    private UUID id;

    private CartReference cart;

    private ProductReference product;

    private int quantity;

    private Instant addedAt;
}
