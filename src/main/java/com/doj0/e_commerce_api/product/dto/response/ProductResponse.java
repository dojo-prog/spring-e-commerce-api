package com.doj0.e_commerce_api.product.dto.response;

import com.doj0.e_commerce_api.category.dto.response.CategoryReference;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class ProductResponse {

    private UUID id;

    private String sku;

    private String name;

    private String description;

    private BigDecimal price;

    private CategoryReference category;

    private boolean active;

    private ProductInventory inventory;

    private Instant createdAt;

    private Instant updatedAt;
}
