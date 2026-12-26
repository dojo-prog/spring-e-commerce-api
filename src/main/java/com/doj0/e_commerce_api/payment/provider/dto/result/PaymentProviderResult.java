package com.doj0.e_commerce_api.payment.provider.dto.result;

import com.doj0.e_commerce_api.payment.provider.enums.PaymentProviderOutcome;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class PaymentProviderResult {

    private PaymentProviderOutcome outcome;

    private String providerReference;

    private String failureReason;
}
