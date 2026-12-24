package com.doj0.e_commerce_api.user.dto.response;

import java.util.UUID;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class UserReference {

    private UUID id;

    private String email;

    private String firstName;

    private String lastName;
}
