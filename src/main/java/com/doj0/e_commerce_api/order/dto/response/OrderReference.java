package com.doj0.e_commerce_api.order.dto.response;

import java.util.UUID;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class OrderReference {

    private UUID id;

    private String orderNumber;
}
