package com.doj0.e_commerce_api.checkout.service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;

import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;

import com.doj0.e_commerce_api.address.entity.Address;
import com.doj0.e_commerce_api.address.repository.AddressRepository;
import com.doj0.e_commerce_api.cart.entity.Cart;
import com.doj0.e_commerce_api.cart_item.entity.CartItem;
import com.doj0.e_commerce_api.cart_item.repository.CartItemRepository;
import com.doj0.e_commerce_api.checkout.dto.request.CheckoutRequest;
import com.doj0.e_commerce_api.checkout.dto.response.CheckoutResponse;
import com.doj0.e_commerce_api.common.exception.custom.address.AddressNotFoundException;
import com.doj0.e_commerce_api.common.exception.custom.cart.EmptyCartException;
import com.doj0.e_commerce_api.common.exception.custom.cart_item.InvalidCartItemQuantityException;
import com.doj0.e_commerce_api.common.exception.custom.discount_coupon.CouponExpiredException;
import com.doj0.e_commerce_api.common.exception.custom.discount_coupon.CouponMinimumOrderNotMetException;
import com.doj0.e_commerce_api.common.exception.custom.discount_coupon.CouponNotActiveException;
import com.doj0.e_commerce_api.common.exception.custom.discount_coupon.CouponUsageLimitExceededException;
import com.doj0.e_commerce_api.common.exception.custom.discount_coupon.DiscountCouponNotFoundException;
import com.doj0.e_commerce_api.common.exception.custom.discount_coupon.InvalidCouponTypeException;
import com.doj0.e_commerce_api.common.exception.custom.inventory.InventoryNotFoundException;
import com.doj0.e_commerce_api.common.exception.custom.order.InvalidOrderAmountException;
import com.doj0.e_commerce_api.common.exception.custom.product.ProductUnavailableException;
import com.doj0.e_commerce_api.discount_coupon.entity.DiscountCoupon;
import com.doj0.e_commerce_api.discount_coupon.enums.DiscountType;
import com.doj0.e_commerce_api.discount_coupon.mapper.DiscountCouponMapper;
import com.doj0.e_commerce_api.discount_coupon.repository.DiscountCouponRepository;
import com.doj0.e_commerce_api.discount_coupon_usage.entity.DiscountCouponUsage;
import com.doj0.e_commerce_api.discount_coupon_usage.repository.DiscountCouponUsageRepository;
import com.doj0.e_commerce_api.inventory.entity.Inventory;
import com.doj0.e_commerce_api.inventory.dto.request.UpdateInventoryRequest;
import com.doj0.e_commerce_api.inventory.service.AdminInventoryService;
import com.doj0.e_commerce_api.order.dto.response.OrderResponse;
import com.doj0.e_commerce_api.order.entity.Order;
import com.doj0.e_commerce_api.order.enums.OrderStatus;
import com.doj0.e_commerce_api.order.mapper.OrderMapper;
import com.doj0.e_commerce_api.order.repository.OrderRepository;
import com.doj0.e_commerce_api.order_item.dto.response.OrderItemResponse;
import com.doj0.e_commerce_api.order_item.entity.OrderItem;
import com.doj0.e_commerce_api.order_item.mapper.OrderItemMapper;
import com.doj0.e_commerce_api.order_item.repository.OrderItemRepository;
import com.doj0.e_commerce_api.payment.dto.request.PayOrderRequest;
import com.doj0.e_commerce_api.payment.dto.response.PaymentResponse;
import com.doj0.e_commerce_api.payment.entity.Payment;
import com.doj0.e_commerce_api.payment.mapper.PaymentMapper;
import com.doj0.e_commerce_api.payment.service.PaymentService;
import com.doj0.e_commerce_api.product.entity.Product;
import com.doj0.e_commerce_api.user.entity.User;
import com.doj0.e_commerce_api.user.service.UserService;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class CheckoutService {

    private static final BigDecimal SHIPPING_FEE = new BigDecimal("0.00");
    private static final BigDecimal ZERO_AMOUNT = new BigDecimal("0.00");

    private final UserService userService;

    private final CartItemRepository cartItemRepository;
    private final AddressRepository addressRepository;
    private final OrderRepository orderRepository;
    private final OrderItemRepository orderItemRepository;
    private final DiscountCouponRepository discountCouponRepository;
    private final DiscountCouponUsageRepository discountCouponUsageRepository;

    private final AdminInventoryService adminInventoryService;
    private final PaymentService paymentService;

    private final OrderMapper orderMapper;
    private final OrderItemMapper orderItemMapper;
    private final PaymentMapper paymentMapper;
    private final DiscountCouponMapper discountCouponMapper;

    @Transactional
    public CheckoutResponse checkout(
        Authentication authentication,
        CheckoutRequest req
    ) {
        User user = userService.getCurrentUser(authentication);

        Cart cart = user.getCart();

        List<CartItem> cartItems = cart.getCartItems();

        if (cartItems == null || cartItems.isEmpty()) {
            throw new EmptyCartException("Cart is empty");
        }

        // Address Lookup

        Address address = addressRepository
            .findByIdAndUserId(req.getAddressId(), user.getId())
            .orElseThrow(() ->
                new AddressNotFoundException("Address not found")
            );

        Map<String, Object> shippingAddressSnapshot =
            buildShippingAddressSnapshot(address);


        // Order items instantiation 
        // And subtotal calculation

        List<OrderItem> orderItems = new ArrayList<>();
        BigDecimal subtotal = ZERO_AMOUNT;

        for (CartItem cartItem : cartItems) {
            int quantity = cartItem.getQuantity();

            if (quantity <= 0) {
                throw new InvalidCartItemQuantityException(
                    "Cart item quantity must be greater than zero"
                );
            }

            Product product = cartItem.getProduct();

            if (!product.isActive()) {
                throw new ProductUnavailableException(
                    "Product is not available: " + product.getName()
                );
            }

            BigDecimal unitPrice = product.getPrice()
                .setScale(2, RoundingMode.HALF_UP);

            BigDecimal lineTotal = unitPrice
                .multiply(BigDecimal.valueOf(quantity))
                .setScale(2, RoundingMode.HALF_UP);

            OrderItem orderItem = new OrderItem();

            orderItem.setProduct(product);
            orderItem.setProductName(product.getName());
            orderItem.setSku(product.getSku());
            orderItem.setUnitPrice(unitPrice);
            orderItem.setQuantity(quantity);
            orderItem.setLineTotal(lineTotal);

            orderItems.add(orderItem);
            subtotal = subtotal.add(lineTotal);
        }

        subtotal = subtotal.setScale(2, RoundingMode.HALF_UP);


        // Discount Coupon Handling

        DiscountCoupon coupon = null;
        BigDecimal discountAmount = ZERO_AMOUNT;

        if (req.getCouponCode() != null &&
            !req.getCouponCode().isBlank()
        ) {
            coupon = discountCouponRepository
                .findByCodeForUpdate(req.getCouponCode().trim())
                .orElseThrow(() ->
                    new DiscountCouponNotFoundException(
                        "Discount coupon not found"
                    )
                );

            validateCouponForCheckout(coupon, subtotal);
            discountAmount = calculateDiscount(coupon, subtotal);
        }

        // Total Amount Calculation

        BigDecimal totalAmount = subtotal
            .subtract(discountAmount)
            .add(SHIPPING_FEE)
            .setScale(2, RoundingMode.HALF_UP);

        if (totalAmount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new InvalidOrderAmountException(
                "Order total amount must be greater than zero"
            );
        }

        String orderNumber = generateOrderNumber();

        // Order Instantiation
    
        Order order = new Order();

        order.setOrderNumber(orderNumber);
        order.setUser(user);
        order.setStatus(OrderStatus.PENDING_PAYMENT);
        order.setSubtotal(subtotal);
        order.setDiscountAmount(discountAmount);
        order.setShippingFee(SHIPPING_FEE);
        order.setTotalAmount(totalAmount);
        order.setShippingAddressSnapshot(shippingAddressSnapshot);

        // Save Order

        Order savedOrder = orderRepository.saveAndFlush(order);

        for (OrderItem orderItem : orderItems) {
            orderItem.setOrder(savedOrder);
        }

        // Save Order Items

        List<OrderItem> savedOrderItems =
            orderItemRepository.saveAll(orderItems);


        // Increment Reserved Stock on Inventory 

        for (CartItem cartItem : cartItems) {
            reserveStock(cartItem, orderNumber);
        }

        // Instantiate and Save Discount Coupon Usage

        if (coupon != null) {
            coupon.setUsageCount(coupon.getUsageCount() + 1);

            DiscountCouponUsage usage = new DiscountCouponUsage();

            usage.setCoupon(coupon);
            usage.setUser(user);
            usage.setOrder(savedOrder);

            discountCouponUsageRepository.save(usage);
        }

        // Invoke Pay Order service

        PayOrderRequest payOrderReq = new PayOrderRequest();

        payOrderReq.setOrderId(savedOrder.getId());
        payOrderReq.setPaymentMethod(req.getPaymentMethod());

        Payment savedPayment = paymentService.payOrder(
            authentication,
            payOrderReq
        );

        // Clear User Cart Items

        cartItemRepository.deleteAll(cartItems);
        

        // Construct CheckoutResponse

        List<OrderItemResponse> itemResponses = savedOrderItems.stream()
            .map(orderItemMapper::toResponse)
            .toList();

        OrderResponse orderResponse = orderMapper.toResponse(savedOrder);
        PaymentResponse paymentResponse =
            paymentMapper.toResponse(savedPayment);

        CheckoutResponse response = new CheckoutResponse();

        response.setOrder(orderResponse);
        response.setPayment(paymentResponse);
        response.setItems(itemResponses);
        response.setCoupon(
            coupon != null
                ? discountCouponMapper.toReference(coupon)
                : null
        );

        return response;
    }

    // Helper

    private Map<String, Object> buildShippingAddressSnapshot(
        Address address
    ) {
        Map<String, Object> snapshot = new LinkedHashMap<>();

        snapshot.put("recipientName", address.getRecipientName());
        snapshot.put("phoneNumber", address.getPhoneNumber());
        snapshot.put("addressLine", address.getAddressLine());
        snapshot.put("barangay", address.getBarangay());
        snapshot.put("city", address.getCity());
        snapshot.put("province", address.getProvince());
        snapshot.put("postalCode", address.getPostalCode());

        return snapshot;
    }

    private void validateCouponForCheckout(
        DiscountCoupon coupon,
        BigDecimal subtotal
    ) {
        if (!coupon.isActive()) {
            throw new CouponNotActiveException(
                "Coupon is not active"
            );
        }

        LocalDate today = LocalDate.now();

        if (today.isBefore(coupon.getStartDate())) {
            throw new CouponNotActiveException(
                "Coupon is not active yet"
            );
        }

        if (today.isAfter(coupon.getEndDate())) {
            throw new CouponExpiredException(
                "Coupon has expired"
            );
        }

        if (coupon.getUsageCount() >= coupon.getUsageLimit()) {
            throw new CouponUsageLimitExceededException(
                "Coupon usage limit exceeded"
            );
        }

        if (subtotal.compareTo(coupon.getMinOrderAmount()) < 0) {
            throw new CouponMinimumOrderNotMetException(
                "Minimum order amount not met"
            );
        }
    }

    private BigDecimal calculateDiscount(
        DiscountCoupon coupon,
        BigDecimal subtotal
    ) {
        if (coupon.getType() == null) {
            throw new InvalidCouponTypeException(
                "Invalid coupon type"
            );
        }

        BigDecimal discount;

        if (coupon.getType() == DiscountType.FIXED_AMOUNT) {
            discount = coupon.getValue();
        } else if (coupon.getType() == DiscountType.PERCENTAGE) {
            discount = subtotal
                .multiply(coupon.getValue())
                .divide(
                    BigDecimal.valueOf(100),
                    2,
                    RoundingMode.HALF_UP
                );
        } else {
            throw new InvalidCouponTypeException(
                "Invalid coupon type"
            );
        }

        if (coupon.getMaxDiscount() != null &&
            discount.compareTo(coupon.getMaxDiscount()) > 0
        ) {
            discount = coupon.getMaxDiscount();
        }

        if (discount.compareTo(subtotal) > 0) {
            discount = subtotal;
        }

        return discount.setScale(2, RoundingMode.HALF_UP);
    }

    private String generateOrderNumber() {
        return "ORD-" + UUID.randomUUID()
            .toString()
            .replace("-", "")
            .toUpperCase(Locale.ROOT);
    }

    private void reserveStock(
        CartItem cartItem,
        String orderNumber
    ) {
        Inventory inventory = cartItem.getProduct().getInventory();

        if (inventory == null) {
            throw new InventoryNotFoundException(
                "Inventory not found for product"
            );
        }

        UpdateInventoryRequest req = new UpdateInventoryRequest();

        req.setQuantity(cartItem.getQuantity());
        req.setReferenceId(orderNumber);
        req.setReason("Checkout stock reservation");

        adminInventoryService.addReservation(
            inventory.getId(),
            req
        );
    }
}
