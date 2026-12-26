package com.doj0.e_commerce_api.cart_item.controller;

import java.util.List;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.doj0.e_commerce_api.cart_item.dto.request.AddToCartRequest;
import com.doj0.e_commerce_api.cart_item.dto.request.UpdateCartItemRequest;
import com.doj0.e_commerce_api.cart_item.dto.response.CartItemResponse;
import com.doj0.e_commerce_api.cart_item.entity.CartItem;
import com.doj0.e_commerce_api.cart_item.mapper.CartItemMapper;
import com.doj0.e_commerce_api.cart_item.service.CartItemService;
import com.doj0.e_commerce_api.common.dto.response.ApiResponse;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/v1/cart/items")
@PreAuthorize("isAuthenticated()")
@RequiredArgsConstructor
public class CartItemController {

    private final CartItemService cartItemService;
    private final CartItemMapper cartItemMapper;

    @GetMapping
    public ResponseEntity<ApiResponse<List<CartItemResponse>>> getCartItems(
        Authentication authentication
    ) {
        List<CartItemResponse> response = cartItemService
            .getUserCartItems(authentication)
            .stream()
            .map(cartItemMapper::toResponse)
            .toList();

        return ResponseEntity.ok(
            ApiResponse.success(
                "Cart items retrieved successfully",
                response
            )
        );
    }

    @PostMapping
    public ResponseEntity<ApiResponse<CartItemResponse>> addToCart(
        Authentication authentication,
        @Valid @RequestBody AddToCartRequest req
    ) {
        CartItem cartItem = cartItemService.addToCart(
            authentication,
            req
        );

        return ResponseEntity.status(HttpStatus.CREATED).body(
            ApiResponse.success(
                "Item added to cart successfully",
                cartItemMapper.toResponse(cartItem)
            )
        );
    }

    @PatchMapping
    public ResponseEntity<ApiResponse<CartItemResponse>> updateCartItem(
        Authentication authentication,
        @Valid @RequestBody UpdateCartItemRequest req
    ) {
        CartItem cartItem = cartItemService.updateCartItemQty(
            authentication,
            req
        );

        return ResponseEntity.ok(
            ApiResponse.success(
                "Cart item updated successfully",
                cartItemMapper.toResponse(cartItem)
            )
        );
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> removeFromCart(
        Authentication authentication,
        @PathVariable UUID id
    ) {
        cartItemService.removeFromCart(authentication, id);

        return ResponseEntity.ok(
            ApiResponse.<Void>success(
                "Item removed from cart successfully"
            )
        );
    }
}
