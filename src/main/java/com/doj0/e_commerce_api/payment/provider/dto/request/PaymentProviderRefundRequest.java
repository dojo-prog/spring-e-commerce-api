package com.doj0.e_commerce_api.payment.provider.dto.request;

import java.math.BigDecimal;
import java.util.UUID;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class PaymentProviderRefundRequest {

    private UUID paymentId;

    private UUID orderId;

    private String orderNumber;

    private BigDecimal amount;

    private String providerReference;

    private String idempotencyKey;
}
