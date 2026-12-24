package com.doj0.e_commerce_api.auth.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class RegisterRequest {
    
    @NotBlank(message = "Email is required")
    @Email(message = "Invalid email format")
    private String email;

    @NotBlank(message = "Password is required")
    @Size(min = 6, message = "Password must be at least 6 characters long")
    @Size(max = 128, message = "Password cannot exceed 128 characters")
    private String password;

    @NotBlank(message = "Confirmation password is required")
    private String confirmPassword;
    
    @NotBlank(message = "First name is required")
    @Size(min = 2, max = 150, message = "First name must be between 2 and 150 characters")
    private String firstName; 

    @NotBlank(message = "Last name is required")
    @Size(min = 2, max = 150, message = "Last name must be between 2 and 150 characters")
    private String lastName;
}
