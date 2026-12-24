package com.doj0.e_commerce_api.order_item.dto.response;

import com.doj0.e_commerce_api.order.dto.response.OrderReference;
import com.doj0.e_commerce_api.product.dto.response.ProductReference;
import java.math.BigDecimal;
import java.util.UUID;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class OrderItemResponse {

    private UUID id;

    private OrderReference order;

    private ProductReference product;

    private String productName;

    private String sku;

    private BigDecimal unitPrice;

    private int quantity;

    private BigDecimal lineTotal;
}
