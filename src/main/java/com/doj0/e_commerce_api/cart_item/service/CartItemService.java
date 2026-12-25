package com.doj0.e_commerce_api.cart_item.service;

import java.util.List;
import java.util.UUID;

import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;

import com.doj0.e_commerce_api.cart_item.dto.request.AddToCartRequest;
import com.doj0.e_commerce_api.cart_item.dto.request.UpdateCartItemRequest;
import com.doj0.e_commerce_api.cart_item.entity.CartItem;
import com.doj0.e_commerce_api.cart_item.mapper.CartItemMapper;
import com.doj0.e_commerce_api.cart_item.repository.CartItemRepository;
import com.doj0.e_commerce_api.common.exception.custom.cart_item.CartItemNotFoundException;
import com.doj0.e_commerce_api.common.exception.custom.inventory.InsufficientStockException;
import com.doj0.e_commerce_api.common.exception.custom.product.ProductNotFoundException;
import com.doj0.e_commerce_api.inventory.entity.Inventory;
import com.doj0.e_commerce_api.product.entity.Product;
import com.doj0.e_commerce_api.product.repository.ProductRepository;
import com.doj0.e_commerce_api.user.entity.User;
import com.doj0.e_commerce_api.user.service.UserService;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class CartItemService {

    private final CartItemRepository cartItemRepository; 
    private final ProductRepository productRepository;

    private final UserService userService;

    private final CartItemMapper cartItemMapper;

    public List<CartItem> getUserCartItems(
        Authentication authentication
    ) {
        User user = userService.getCurrentUser(authentication);
        return user.getCart().getCartItems();
    }

    public CartItem addToCart(
        Authentication authentication, 
        AddToCartRequest req
    ) {
        Product product = productRepository
            .findByIdAndIsActive(req.getProductId())
            .orElseThrow(() -> 
                new ProductNotFoundException("Product not found")
            );

        Inventory inventory = product.getInventory();

        Integer availableQty = 
            inventory.getQuantityOnHand() - 
            inventory.getReservedQuantity();

        User user = userService.getCurrentUser(authentication);

        CartItem existing = cartItemRepository
            .findByCartIdAndProductId(
                user.getId(), 
                product.getId()
            )
            .orElse(null);

        if (existing == null) {

            validateQty(req.getQuantity(), availableQty);

            return cartItemRepository.save(
                cartItemMapper.toEntity(
                    req, 
                    user.getCart(), 
                    product
                )
            ); 

        } else {

            Integer newQty = existing.getQuantity() + req.getQuantity();

            validateQty(newQty, availableQty);

            existing.setQuantity(newQty);

            return existing;
        }
    }

    public CartItem updateCartItemQty(
        Authentication authentication,
        UpdateCartItemRequest req
    ) {
        
        Product product = productRepository
            .findByIdAndIsActive(req.getProductId())
            .orElseThrow(() -> 
                new ProductNotFoundException("Product not found")
            );

        Inventory inventory = product.getInventory();

        Integer availableQty = 
            inventory.getQuantityOnHand() - 
            inventory.getReservedQuantity();

        User user = userService.getCurrentUser(authentication);

        CartItem ci = cartItemRepository
            .findByCartIdAndProductId(
                user.getCart().getId(), 
                product.getId()
            )
            .orElseThrow(() -> 
                new CartItemNotFoundException(
                    "Cart item not found"
                )
            );

        validateQty(req.getQuantity(), availableQty);

        ci.setQuantity(req.getQuantity());

        return ci;
    }

    public void removeFromCart(
        Authentication authentication,
        UUID id
    ) {
        User user = userService.getCurrentUser(authentication);

        CartItem ci = cartItemRepository
            .findByIdAndCartId(id, user.getCart().getId())
            .orElseThrow(() -> 
                new CartItemNotFoundException(
                    "Cart item not found"
                )
            );

        cartItemRepository.delete(ci);
    }

    // Helper

    private void validateQty(Integer qty, Integer available) {
        if (qty.compareTo(available) > 0) {
            throw new InsufficientStockException(
                "Product maximum available stock reached"
            );
        }
    }
}
