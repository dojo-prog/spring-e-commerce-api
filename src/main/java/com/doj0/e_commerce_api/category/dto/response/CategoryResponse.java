package com.doj0.e_commerce_api.category.dto.response;

import java.time.Instant;
import java.util.UUID;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class CategoryResponse {

    private UUID id;

    private String name;

    private String description;

    private boolean active;

    private Instant createdAt;

    private Instant updatedAt;
}
