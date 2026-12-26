package com.doj0.e_commerce_api.payment.provider.dto.request;

import java.math.BigDecimal;
import java.util.UUID;

import com.doj0.e_commerce_api.payment.enums.PaymentMethod;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class PaymentProviderChargeRequest {

    private UUID paymentId;

    private UUID orderId;

    private String orderNumber;

    private BigDecimal amount;

    private PaymentMethod paymentMethod;

    private String idempotencyKey;
}
