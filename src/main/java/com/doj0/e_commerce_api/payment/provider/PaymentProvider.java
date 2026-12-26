package com.doj0.e_commerce_api.payment.provider;

import com.doj0.e_commerce_api.payment.provider.dto.request.PaymentProviderChargeRequest;
import com.doj0.e_commerce_api.payment.provider.dto.request.PaymentProviderRefundRequest;
import com.doj0.e_commerce_api.payment.provider.dto.result.PaymentProviderResult;

public interface PaymentProvider {

    PaymentProviderResult charge(
        PaymentProviderChargeRequest request
    );

    PaymentProviderResult refund(
        PaymentProviderRefundRequest request
    );
}
