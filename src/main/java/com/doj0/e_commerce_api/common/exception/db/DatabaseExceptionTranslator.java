package com.doj0.e_commerce_api.common.exception.db;

import org.postgresql.util.PSQLException;
import org.postgresql.util.ServerErrorMessage;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Component;

import com.doj0.e_commerce_api.common.exception.custom.category.CategoryAlreadyExistsException;
import com.doj0.e_commerce_api.common.exception.custom.cart.CartAlreadyExistsException;
import com.doj0.e_commerce_api.common.exception.custom.cart_item.CartItemAlreadyExistsException;
import com.doj0.e_commerce_api.common.exception.custom.cart_item.InvalidCartItemQuantityException;
import com.doj0.e_commerce_api.common.exception.custom.discount_coupon.CouponCodeAlreadyExistsException;
import com.doj0.e_commerce_api.common.exception.custom.discount_coupon.CouponUsageLimitExceededException;
import com.doj0.e_commerce_api.common.exception.custom.discount_coupon.InvalidCouponDateRangeException;
import com.doj0.e_commerce_api.common.exception.custom.discount_coupon.InvalidCouponTypeException;
import com.doj0.e_commerce_api.common.exception.custom.discount_coupon.InvalidCouponUsageLimitException;
import com.doj0.e_commerce_api.common.exception.custom.discount_coupon.InvalidCouponValueException;
import com.doj0.e_commerce_api.common.exception.custom.discount_coupon_usage.DiscountCouponUsageAlreadyExistsException;
import com.doj0.e_commerce_api.common.exception.custom.inventory.InvalidInventoryQuantityException;
import com.doj0.e_commerce_api.common.exception.custom.inventory.InventoryAlreadyExistsException;
import com.doj0.e_commerce_api.common.exception.custom.order.InvalidOrderAmountException;
import com.doj0.e_commerce_api.common.exception.custom.order.InvalidOrderStatusException;
import com.doj0.e_commerce_api.common.exception.custom.order.OrderNumberAlreadyExistsException;
import com.doj0.e_commerce_api.common.exception.custom.order_item.InvalidOrderItemPriceException;
import com.doj0.e_commerce_api.common.exception.custom.order_item.InvalidOrderItemQuantityException;
import com.doj0.e_commerce_api.common.exception.custom.order_item.InvalidOrderItemTotalException;
import com.doj0.e_commerce_api.common.exception.custom.payment.InvalidPaymentAmountException;
import com.doj0.e_commerce_api.common.exception.custom.payment.InvalidPaymentMethodException;
import com.doj0.e_commerce_api.common.exception.custom.payment.InvalidPaymentStatusException;
import com.doj0.e_commerce_api.common.exception.custom.payment.PaymentAlreadyExistsException;
import com.doj0.e_commerce_api.common.exception.custom.product.InvalidProductPriceException;
import com.doj0.e_commerce_api.common.exception.custom.product.ProductAlreadyExistsException;
import com.doj0.e_commerce_api.common.exception.custom.product.SkuAlreadyExistsException;
import com.doj0.e_commerce_api.common.exception.custom.refresh_token.RefreshTokenAlreadyExistsException;
import com.doj0.e_commerce_api.common.exception.custom.stock_movement.InvalidStockMovementException;
import com.doj0.e_commerce_api.common.exception.custom.user.EmailAlreadyExistsException;
import com.doj0.e_commerce_api.common.exception.custom.user.InvalidUserRoleException;

@Component
public class DatabaseExceptionTranslator {

    public RuntimeException translate(
        DataIntegrityViolationException ex
    ) {

        Throwable cause = ex.getRootCause();

        if (cause instanceof PSQLException psqlException) {

            ServerErrorMessage serverErrorMessage = psqlException.getServerErrorMessage();
            String constraint = serverErrorMessage != null
                ? serverErrorMessage.getConstraint()
                : null;

            return switch (constraint != null ? constraint : "") {

                case "uk_category_name" -> new CategoryAlreadyExistsException(
                    "Category already exists"
                );

                case "uk_product_sku" -> new SkuAlreadyExistsException(
                    "SKU already exists"
                );

                case "uk_product_name_category" -> new ProductAlreadyExistsException(
                    "Product already exists in this category"
                );

                case "chk_product_price" -> new InvalidProductPriceException(
                    "Product price must not be negative"
                );

                case "uk_user_email" -> new EmailAlreadyExistsException(
                    "Email already registered"
                );

                case "chk_user_role" -> new InvalidUserRoleException(
                    "Invalid user role"
                );

                case "uk_refresh_token_hash" -> new RefreshTokenAlreadyExistsException(
                    "Refresh token already exists"
                );

                case "uk_cart_user" -> new CartAlreadyExistsException(
                    "Cart already exists for this user"
                );

                case "uk_cart_item_cart_product" -> new CartItemAlreadyExistsException(
                    "Product already exists in this cart"
                );

                case "chk_cart_item_quantity" -> new InvalidCartItemQuantityException(
                    "Cart item quantity must be greater than zero"
                );

                case "uk_inventory_product" -> new InventoryAlreadyExistsException(
                    "Inventory already exists for this product"
                );

                case "chk_inventory_quantity_on_hand" -> new InvalidInventoryQuantityException(
                    "Quantity on hand must not be negative"
                );

                case "chk_inventory_reserved_quantity" -> new InvalidInventoryQuantityException(
                    "Reserved quantity must not be negative"
                );

                case "chk_inventory_quantity_on_hand_reserved_quantity" -> new InvalidInventoryQuantityException(
                    "Quantity on hand must not be less than reserved quantity"
                );

                case "chk_stock_movement_type" -> new InvalidStockMovementException(
                    "Invalid stock movement type"
                );

                case "chk_stock_movement_quantity" -> new InvalidStockMovementException(
                    "Stock movement quantity must be greater than zero"
                );

                case "uk_discount_coupon_code" -> new CouponCodeAlreadyExistsException(
                    "Coupon code already exists"
                );

                case "chk_discount_coupon_value" -> new InvalidCouponValueException(
                    "Coupon value must be greater than zero"
                );

                case "chk_discount_coupon_percentage" -> new InvalidCouponValueException(
                    "Percentage discount must not exceed 100"
                );

                case "chk_discount_coupon_min_order_amount" -> new InvalidCouponValueException(
                    "Minimum order amount must not be negative"
                );

                case "chk_discount_coupon_max_discount" -> new InvalidCouponValueException(
                    "Maximum discount must be greater than zero"
                );

                case "chk_discount_coupon_usage_limit" -> new InvalidCouponUsageLimitException(
                    "Coupon usage limit must be greater than zero"
                );

                case "chk_discount_coupon_usage_count" -> new CouponUsageLimitExceededException(
                    "Coupon usage limit exceeded"
                );

                case "chk_discount_coupon_start_end_date" -> new InvalidCouponDateRangeException(
                    "Coupon start date must be before end date"
                );

                case "chk_discount_coupon_type" -> new InvalidCouponTypeException(
                    "Invalid coupon type"
                );

                case "uk_order_number" -> new OrderNumberAlreadyExistsException(
                    "Order number already exists"
                );

                case "chk_order_status" -> new InvalidOrderStatusException(
                    "Invalid order status"
                );

                case "chk_order_subtotal" -> new InvalidOrderAmountException(
                    "Order subtotal must not be negative"
                );

                case "chk_order_discount_amount" -> new InvalidOrderAmountException(
                    "Order discount amount must not be negative"
                );

                case "chk_order_shipping_fee" -> new InvalidOrderAmountException(
                    "Order shipping fee must not be negative"
                );

                case "chk_order_total_amount" -> new InvalidOrderAmountException(
                    "Order total amount must be greater than zero"
                );

                case "chk_order_total_calculation" -> new InvalidOrderAmountException(
                    "Order total amount calculation is invalid"
                );

                case "chk_order_discount_limit" -> new InvalidOrderAmountException(
                    "Order discount amount must not exceed subtotal"
                );

                case "chk_order_item_unit_price" -> new InvalidOrderItemPriceException(
                    "Order item unit price must not be negative"
                );

                case "chk_order_item_quantity" -> new InvalidOrderItemQuantityException(
                    "Order item quantity must be greater than zero"
                );

                case "chk_order_item_line_total" -> new InvalidOrderItemTotalException(
                    "Order item line total is invalid"
                );

                case "uk_discount_coupon_usage_coupon_order" -> new DiscountCouponUsageAlreadyExistsException(
                    "Coupon has already been applied to this order"
                );

                case "uk_discount_coupon_usage_order" -> new DiscountCouponUsageAlreadyExistsException(
                    "A coupon has already been applied to this order"
                );

                case "uk_payment_order" -> new PaymentAlreadyExistsException(
                    "Payment already exists for this order"
                );

                case "chk_payment_amount" -> new InvalidPaymentAmountException(
                    "Payment amount must be greater than zero"
                );

                case "chk_payment_status" -> new InvalidPaymentStatusException(
                    "Invalid payment status"
                );

                case "chk_payment_method" -> new InvalidPaymentMethodException(
                    "Invalid payment method"
                );

                default ->
                    new RuntimeException(
                        "A database constraint was violated"
                    );
            };

        }

        throw new RuntimeException(
            "A database constraint was violated"
        );
    }
}
