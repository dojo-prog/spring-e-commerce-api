package com.doj0.e_commerce_api.payment.dto.request;

import com.doj0.e_commerce_api.common.dto.request.PaginatedSearch;
import com.doj0.e_commerce_api.payment.enums.PaymentMethod;
import com.doj0.e_commerce_api.payment.enums.PaymentSortField;
import com.doj0.e_commerce_api.payment.enums.PaymentStatus;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

import org.springframework.data.domain.Sort;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class PaymentSearchRequest extends PaginatedSearch {

    private UUID orderId;

    private PaymentStatus status;

    private PaymentMethod paymentMethod;

    @Size(max = 255, message = "Transaction reference must not exceed 255 characters")
    private String transactionReference;

    @DecimalMin(value = "0.00", message = "Minimum amount must not be negative")
    private BigDecimal minAmount;

    @DecimalMin(value = "0.00", message = "Maximum amount must not be negative")
    private BigDecimal maxAmount;

    private Instant createdFrom;

    private Instant createdTo;

    private PaymentSortField sortBy = PaymentSortField.CREATED_AT;

    private Sort.Direction direction = Sort.Direction.DESC;
}
