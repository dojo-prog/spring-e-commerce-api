package com.doj0.e_commerce_api.payment.dto.response;

import com.doj0.e_commerce_api.order.dto.response.OrderReference;
import com.doj0.e_commerce_api.payment.enums.PaymentMethod;
import com.doj0.e_commerce_api.payment.enums.PaymentStatus;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class PaymentResponse {

    private UUID id;

    private OrderReference order;

    private BigDecimal amount;

    private PaymentStatus status;

    private PaymentMethod paymentMethod;

    private String transactionReference;

    private Instant createdAt;

    private Instant updatedAt;
}
