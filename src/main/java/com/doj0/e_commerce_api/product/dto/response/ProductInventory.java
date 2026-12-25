package com.doj0.e_commerce_api.product.dto.response;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ProductInventory {

    private Integer quantityOnHand; 
    
    private Integer reservedQuantity;
}
