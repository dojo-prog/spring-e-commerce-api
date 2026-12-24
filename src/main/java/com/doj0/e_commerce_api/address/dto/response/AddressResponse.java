package com.doj0.e_commerce_api.address.dto.response;

import com.doj0.e_commerce_api.user.dto.response.UserReference;
import java.time.Instant;
import java.util.UUID;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class AddressResponse {

    private UUID id;

    private UserReference user;

    private String recipientName;

    private String phoneNumber;

    private String addressLine;

    private String barangay;

    private String city;

    private String province;

    private String postalCode;

    private Boolean defaultAddress;

    private Instant createdAt;

    private Instant updatedAt;
}
