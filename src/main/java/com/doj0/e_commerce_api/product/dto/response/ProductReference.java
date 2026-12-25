package com.doj0.e_commerce_api.product.dto.response;

import java.math.BigDecimal;
import java.util.UUID;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class ProductReference {

    private UUID id;

    private String sku;

    private String name;

    private BigDecimal price;

    private ProductInventory inventory;
}
