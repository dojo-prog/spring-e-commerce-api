package com.doj0.e_commerce_api.order_item.dto.request;

import com.doj0.e_commerce_api.common.dto.request.PaginatedSearch;
import com.doj0.e_commerce_api.order_item.enums.OrderItemSortField;
import jakarta.validation.constraints.Size;
import java.util.UUID;

import org.springframework.data.domain.Sort;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class OrderItemSearchRequest extends PaginatedSearch {

    private UUID orderId;

    private UUID productId;

    @Size(max = 255, message = "SKU must not exceed 255 characters")
    private String sku;

    @Size(max = 150, message = "Keyword must not exceed 150 characters")
    private String keyword;

    private OrderItemSortField sortBy = OrderItemSortField.PRODUCT_NAME;

    private Sort.Direction direction = Sort.Direction.ASC;
}
