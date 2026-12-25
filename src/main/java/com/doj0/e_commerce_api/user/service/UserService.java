package com.doj0.e_commerce_api.user.service;

import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;

import com.doj0.e_commerce_api.security.model.CustomUserDetails;
import com.doj0.e_commerce_api.user.entity.User;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class UserService {

    public User getCurrentUser(Authentication authentication) {
        CustomUserDetails currentUserDetails = 
            (CustomUserDetails) authentication.getPrincipal();

        return currentUserDetails.getUser();
    }
}
