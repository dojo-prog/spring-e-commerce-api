package com.doj0.e_commerce_api.address.mapper;

import org.springframework.stereotype.Component;

import com.doj0.e_commerce_api.address.dto.request.CreateAddressRequest;
import com.doj0.e_commerce_api.address.dto.request.UpdateAddressRequest;
import com.doj0.e_commerce_api.address.dto.response.AddressResponse;
import com.doj0.e_commerce_api.address.entity.Address;
import com.doj0.e_commerce_api.user.entity.User;
import com.doj0.e_commerce_api.user.mapper.UserMapper;

@Component
public class AddressMapper {

    private final UserMapper userMapper;

    public AddressMapper(UserMapper userMapper) {
        this.userMapper = userMapper;
    }

    public Address toEntity(
        CreateAddressRequest dto,
        User user
    ) {
        Address address = new Address();

        address.setUser(user);
        address.setRecipientName(dto.getRecipientName() != null ? dto.getRecipientName().trim() : null);
        address.setPhoneNumber(dto.getPhoneNumber());
        address.setAddressLine(dto.getAddressLine());
        address.setBarangay(dto.getBarangay());
        address.setCity(dto.getCity());
        address.setProvince(dto.getProvince());
        address.setPostalCode(dto.getPostalCode());

        if (dto.getDefaultAddress() != null) {
            address.setDefaultAddress(dto.getDefaultAddress());
        }

        return address;
    }

    public void updateEntity(
        UpdateAddressRequest dto,
        Address address
    ) {
        address.setRecipientName(dto.getRecipientName() != null ? dto.getRecipientName().trim() : null);
        address.setPhoneNumber(dto.getPhoneNumber());
        address.setAddressLine(dto.getAddressLine());
        address.setBarangay(dto.getBarangay());
        address.setCity(dto.getCity());
        address.setProvince(dto.getProvince());
        address.setPostalCode(dto.getPostalCode());
        address.setDefaultAddress(dto.getDefaultAddress());
    }

    public AddressResponse toResponse(
        Address address
    ) {
        if (address == null) return null;

        AddressResponse res = new AddressResponse();

        res.setId(address.getId());
        res.setUser(userMapper.toReference(address.getUser()));
        res.setRecipientName(address.getRecipientName());
        res.setPhoneNumber(address.getPhoneNumber());
        res.setAddressLine(address.getAddressLine());
        res.setBarangay(address.getBarangay());
        res.setCity(address.getCity());
        res.setProvince(address.getProvince());
        res.setPostalCode(address.getPostalCode());
        res.setDefaultAddress(address.getDefaultAddress());
        res.setCreatedAt(address.getCreatedAt());
        res.setUpdatedAt(address.getUpdatedAt());

        return res;
    }
}
