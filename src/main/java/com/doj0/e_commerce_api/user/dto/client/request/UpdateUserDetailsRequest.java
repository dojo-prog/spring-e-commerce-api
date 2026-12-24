package com.doj0.e_commerce_api.user.dto.client.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class UpdateUserDetailsRequest {

    @NotBlank(message = "First name is required")
    @Size(min = 2, max = 150, message = "First name must be between 2 and 150 characters")
    private String firstName; 

    @NotBlank(message = "Last name is required")
    @Size(min = 2, max = 150, message = "Last name must be between 2 and 150 characters")
    private String lastName;
}
