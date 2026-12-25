package com.doj0.e_commerce_api.address.service;

import java.util.List;
import java.util.UUID;

import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;

import com.doj0.e_commerce_api.address.dto.request.CreateAddressRequest;
import com.doj0.e_commerce_api.address.dto.request.UpdateAddressRequest;
import com.doj0.e_commerce_api.address.entity.Address;
import com.doj0.e_commerce_api.address.mapper.AddressMapper;
import com.doj0.e_commerce_api.address.repository.AddressRepository;
import com.doj0.e_commerce_api.common.exception.custom.address.AddressLimitExceededException;
import com.doj0.e_commerce_api.common.exception.custom.address.AddressNotFoundException;
import com.doj0.e_commerce_api.security.model.CustomUserDetails;
import com.doj0.e_commerce_api.user.entity.User;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class AddressService {

    private final AddressRepository addressRepository;
    private final AddressMapper addressMapper; 


    public List<Address> getUserAddresses(
        Authentication authentication
    ) {
        return getCurrentUser(authentication)
            .getAddresses();
    }

    public Address getUserAddressById(
        Authentication authentication,
        UUID id
    ) {
        User currUser = getCurrentUser(authentication);

        return addressRepository
            .findByIdAndUserId(id, currUser.getId())
            .orElseThrow(() -> 
                new AddressNotFoundException("Address not found")
            );
    }

    @Transactional
    public Address createUserAddress(
        Authentication authentication, 
        CreateAddressRequest req
    ) {
        User currUser = getCurrentUser(authentication);

        if (currUser.getAddresses().stream().count() >= 3) {
            throw new AddressLimitExceededException(
                "Maximum address record reached (3 max)"
            );
        }

        Address defaultAddress = addressRepository
            .findUserDefaultAddress(currUser.getId())
            .orElse(null);

        if (defaultAddress != null &&
            req.getDefaultAddress() 
        ) {
            defaultAddress.setDefaultAddress(false);
        }

        Address address = addressMapper.toEntity(req, currUser);

        return addressRepository.save(address);
    }

    @Transactional
    public Address updateUserAddress(
        Authentication authentication,
        UUID id,  
        UpdateAddressRequest req
    ) {
        User currUser = getCurrentUser(authentication);

        Address address = addressRepository
            .findByIdAndUserId(id, currUser.getId())
            .orElseThrow(() -> 
                new AddressNotFoundException("Address not found")
            );
        
        addressMapper.updateEntity(req, address);

        return address;
    }

    @Transactional
    public void deleteUserAddress(
        Authentication authentication,
        UUID id
    ) {
        User currUser = getCurrentUser(authentication);

        Address address = addressRepository
            .findByIdAndUserId(id, currUser.getId())
            .orElseThrow(() -> 
                new AddressNotFoundException("Address not found")
            );

        addressRepository.delete(address);
    }

    @Transactional
    public Address setUserAddressAsDefault(
        Authentication authentication,
        UUID id
    ) {
        User currUser = getCurrentUser(authentication);

        Address address = addressRepository
            .findByIdAndUserId(id, currUser.getId())
            .orElseThrow(() -> 
                new AddressNotFoundException("Address not found")
            );

        Address currDefaultAddress = addressRepository
            .findUserDefaultAddress(currUser.getId())
            .orElse(null);

        if (currDefaultAddress != null) {
            currDefaultAddress.setDefaultAddress(false);
        }

        address.setDefaultAddress(true);

        return address;
    }

    // Helper

    private User getCurrentUser(Authentication authentication) {
        CustomUserDetails currentUserDetails = 
            (CustomUserDetails) authentication.getPrincipal();

        return currentUserDetails.getUser();
    }
}
