package com.doj0.e_commerce_api.payment.provider;

import java.util.UUID;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import com.doj0.e_commerce_api.payment.provider.dto.request.PaymentProviderChargeRequest;
import com.doj0.e_commerce_api.payment.provider.dto.request.PaymentProviderRefundRequest;
import com.doj0.e_commerce_api.payment.provider.dto.result.PaymentProviderResult;
import com.doj0.e_commerce_api.payment.provider.enums.PaymentProviderOutcome;

@Component
@ConditionalOnProperty(
    prefix = "payment",
    name = "provider",
    havingValue = "mock",
    matchIfMissing = true
)
public class MockPaymentProvider implements PaymentProvider {

    @Value("${payment.mock.charge-outcome}")
    private final PaymentProviderOutcome chargeOutcome;
    private final PaymentProviderOutcome refundOutcome;

    public MockPaymentProvider(
        @Value("${payment.mock.charge-outcome:SUCCESS}")
        PaymentProviderOutcome chargeOutcome,
        @Value("${payment.mock.refund-outcome:SUCCESS}")
        PaymentProviderOutcome refundOutcome
    ) {
        this.chargeOutcome = chargeOutcome;
        this.refundOutcome = refundOutcome;
    }

    @Override
    public PaymentProviderResult charge(
        PaymentProviderChargeRequest request
    ) {
        PaymentProviderResult result = new PaymentProviderResult();

        if (chargeOutcome == PaymentProviderOutcome.FAILED) {
            result.setOutcome(PaymentProviderOutcome.FAILED);
            result.setFailureReason("Mock payment charge failed");
            return result;
        }

        result.setOutcome(PaymentProviderOutcome.SUCCESS);
        result.setProviderReference(
            buildReference(
                "MOCK-",
                request.getIdempotencyKey()
            )
        );

        return result;
    }

    @Override
    public PaymentProviderResult refund(
        PaymentProviderRefundRequest request
    ) {
        PaymentProviderResult result = new PaymentProviderResult();

        if (refundOutcome == PaymentProviderOutcome.FAILED) {
            result.setOutcome(PaymentProviderOutcome.FAILED);
            result.setFailureReason("Mock payment refund failed");
            return result;
        }

        result.setOutcome(PaymentProviderOutcome.SUCCESS);
        result.setProviderReference(
            buildReference(
                "MOCK-REFUND-",
                request.getIdempotencyKey()
            )
        );

        return result;
    }

    // Helper

    private String buildReference(
        String prefix,
        String idempotencyKey
    ) {
        String key = idempotencyKey == null ||
            idempotencyKey.isBlank()
            ? UUID.randomUUID().toString()
            : idempotencyKey;

        String reference = prefix + key;

        return reference.length() > 255
            ? reference.substring(0, 255)
            : reference;
    }
}
