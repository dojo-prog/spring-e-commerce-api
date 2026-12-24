package com.doj0.e_commerce_api.user.dto.response;

import com.doj0.e_commerce_api.user.enums.Role;
import java.time.Instant;
import java.util.UUID;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class UserResponse {

    private UUID id;

    private String email;

    private String firstName;

    private String lastName;

    private Role role;

    private boolean enabled;

    private Instant createdAt;

    private Instant updatedAt;
}
