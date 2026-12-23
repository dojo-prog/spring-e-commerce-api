package com.doj0.e_commerce_api.address.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class UpdateAddressRequest {

    @NotBlank(message = "Recipient name is required")
    @Size(max = 300, message = "Recipient name must not exceed 300 characters")
    private String recipientName;

    @Pattern(regexp = "^[0-9]{11}$", message = "Phone number must be exactly 11 digits")
    private String phoneNumber;

    @NotBlank(message = "Address line is required")
    private String addressLine;

    @NotBlank(message = "Barangay is required")
    @Size(max = 150, message = "Barangay must not exceed 150 characters")
    private String barangay;

    @NotBlank(message = "City is required")
    @Size(max = 150, message = "City must not exceed 150 characters")
    private String city;

    @NotBlank(message = "Province is required")
    @Size(max = 150, message = "Province must not exceed 150 characters")
    private String province;

    @Pattern(regexp = "^[0-9]{4}$", message = "Postal code must be exactly 4 digits")
    private String postalCode;

    @NotNull(message = "Is default address is required")
    private Boolean defaultAddress;
}
