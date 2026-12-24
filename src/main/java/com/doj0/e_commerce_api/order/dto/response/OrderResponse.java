package com.doj0.e_commerce_api.order.dto.response;

import com.doj0.e_commerce_api.order.enums.OrderStatus;
import com.doj0.e_commerce_api.user.dto.response.UserReference;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.Map;
import java.util.UUID;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class OrderResponse {

    private UUID id;

    private String orderNumber;

    private UserReference user;

    private OrderStatus status;

    private BigDecimal subtotal;

    private BigDecimal discountAmount;

    private BigDecimal shippingFee;

    private BigDecimal totalAmount;

    private Map<String, Object> shippingAddressSnapshot;

    private Instant createdAt;

    private Instant updatedAt;
}
