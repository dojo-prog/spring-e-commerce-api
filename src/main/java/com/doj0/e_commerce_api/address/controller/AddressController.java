package com.doj0.e_commerce_api.address.controller;

import java.util.List;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.doj0.e_commerce_api.address.dto.request.CreateAddressRequest;
import com.doj0.e_commerce_api.address.dto.request.UpdateAddressRequest;
import com.doj0.e_commerce_api.address.dto.response.AddressResponse;
import com.doj0.e_commerce_api.address.entity.Address;
import com.doj0.e_commerce_api.address.mapper.AddressMapper;
import com.doj0.e_commerce_api.address.service.AddressService;
import com.doj0.e_commerce_api.common.dto.response.ApiResponse;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/v1/addresses")
@PreAuthorize("isAuthenticated()")
@RequiredArgsConstructor
public class AddressController {

    private final AddressService addressService;
    private final AddressMapper addressMapper;

    @GetMapping
    public ResponseEntity<ApiResponse<List<AddressResponse>>> getAddresses(
        Authentication authentication
    ) {
        List<AddressResponse> response = addressService
            .getUserAddresses(authentication)
            .stream()
            .map(addressMapper::toResponse)
            .toList();

        return ResponseEntity.ok(
            ApiResponse.success(
                "Addresses retrieved successfully",
                response
            )
        );
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<AddressResponse>> getAddressById(
        Authentication authentication,
        @PathVariable UUID id
    ) {
        Address address = addressService.getUserAddressById(
            authentication,
            id
        );

        return ResponseEntity.ok(
            ApiResponse.success(
                "Address retrieved successfully",
                addressMapper.toResponse(address)
            )
        );
    }

    @PostMapping
    public ResponseEntity<ApiResponse<AddressResponse>> createAddress(
        Authentication authentication,
        @Valid @RequestBody CreateAddressRequest req
    ) {
        Address address = addressService.createUserAddress(
            authentication,
            req
        );

        return ResponseEntity.status(HttpStatus.CREATED).body(
            ApiResponse.success(
                "Address created successfully",
                addressMapper.toResponse(address)
            )
        );
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<AddressResponse>> updateAddress(
        Authentication authentication,
        @PathVariable UUID id,
        @Valid @RequestBody UpdateAddressRequest req
    ) {
        Address address = addressService.updateUserAddress(
            authentication,
            id,
            req
        );

        return ResponseEntity.ok(
            ApiResponse.success(
                "Address updated successfully",
                addressMapper.toResponse(address)
            )
        );
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteAddress(
        Authentication authentication,
        @PathVariable UUID id
    ) {
        addressService.deleteUserAddress(authentication, id);

        return ResponseEntity.ok(
            ApiResponse.<Void>success("Address deleted successfully")
        );
    }

    @PatchMapping("/{id}/default")
    public ResponseEntity<ApiResponse<AddressResponse>> setDefaultAddress(
        Authentication authentication,
        @PathVariable UUID id
    ) {
        Address address = addressService.setUserAddressAsDefault(
            authentication,
            id
        );

        return ResponseEntity.ok(
            ApiResponse.success(
                "Default address updated successfully",
                addressMapper.toResponse(address)
            )
        );
    }
}
