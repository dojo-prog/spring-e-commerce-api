package com.doj0.e_commerce_api.user.service;

import java.util.Locale;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.doj0.e_commerce_api.common.exception.custom.user.EmailAlreadyExistsException;
import com.doj0.e_commerce_api.common.exception.custom.user.UserNotFoundException;
import com.doj0.e_commerce_api.security.model.CustomUserDetails;
import com.doj0.e_commerce_api.user.dto.admin.request.CreateUserRequest;
import com.doj0.e_commerce_api.user.dto.admin.request.UpdateUserCredentialsRequest;
import com.doj0.e_commerce_api.user.dto.admin.request.UpdateUserDetailsRequest;
import com.doj0.e_commerce_api.user.dto.admin.request.UpdateUserRoleRequest;
import com.doj0.e_commerce_api.user.dto.admin.request.UserSearchRequest;
import com.doj0.e_commerce_api.user.entity.User;
import com.doj0.e_commerce_api.user.enums.Role;
import com.doj0.e_commerce_api.user.mapper.UserMapper;
import com.doj0.e_commerce_api.user.repository.UserRepository;
import com.doj0.e_commerce_api.user.specification.UserSpecification;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class AdminUserService {

    private final UserRepository userRepository; 
    private final PasswordEncoder passwordEncoder;

    private final UserMapper userMapper;

    public Page<User> getUsers(
        UserSearchRequest req
    ) {
        Specification<User> spec =
            (root, query, cb) -> cb.notEqual(root.get("role"), Role.CUSTOMER);

        if (req.getKeyword() != null) {
            spec = spec.and(
                UserSpecification.hasKeyword(req.getKeyword())
            );
        }

        if (req.getRole() != null && 
            req.getRole() != Role.CUSTOMER    
        ) {
            spec = spec.and(
                UserSpecification.hasRole(req.getRole())
            );
        }

        if (req.getEnabled() != null) {
            spec = spec.and(
                UserSpecification.enabled(req.getEnabled())
            );
        }

        Pageable pageable = PageRequest.of(
            req.getPage(), 
            req.getSize(),
            Sort.by(
                req.getDirection(),
                req.getSortFields().getField()
            )
        );

        return userRepository.findAll(spec, pageable);
    }

    public Page<User> getCustomers(
        UserSearchRequest req
    ) {
        Specification<User> spec =
            (root, query, cb) -> cb.equal(root.get("role"), Role.CUSTOMER);

        if (req.getKeyword() != null) {
            spec = spec.and(
                UserSpecification.hasKeyword(req.getKeyword())
            );
        }

        if (req.getEnabled() != null) {
            spec = spec.and(
                UserSpecification.enabled(req.getEnabled())
            );
        }

        Pageable pageable = PageRequest.of(
            req.getPage(), 
            req.getSize(),
            Sort.by(
                req.getDirection(),
                req.getSortFields().getField()
            )
        );

        return userRepository.findAll(spec, pageable);
    }

    public User getUserById(UUID id) {
        return userRepository.findById(id)
            .orElseThrow(() -> 
                new UserNotFoundException("User not found")
            );
    }
    
    @Transactional
    public User createUser(CreateUserRequest req) {

        String email = req.getEmail().trim()
            .toLowerCase(Locale.ROOT);

        if (userRepository.existsByEmail(email)) {
            throw new EmailAlreadyExistsException(
                "This email is already used"
            );
        }

        if (!req.getPassword().equals(req.getConfirmPassword())) {
            throw new IllegalArgumentException(
                "Passwords don\'t match"
            );
        }

        User user = userMapper.toEntity(
            req, 
            passwordEncoder.encode(
                req.getPassword()
            )
        );

        return userRepository.save(user);
    }

    @Transactional
    public User updateUserDetails(
        Authentication authentication,
        UpdateUserDetailsRequest req
    ) {
        
        CustomUserDetails currentUserDetails = 
            (CustomUserDetails) authentication.getPrincipal();

        User currentUser = currentUserDetails.getUser();

        currentUser.setFirstName(req.getFirstName().trim());
        currentUser.setLastName(req.getLastName().trim());

        return currentUser;
    }

    @Transactional
    public User updateUserCredentials(
        UUID id, 
        UpdateUserCredentialsRequest req
    ) {

        User user = userRepository.findByIdForUpdate(id)
            .orElseThrow(() -> 
                new UserNotFoundException(
                    "User not found"
                )
            );

        String email = req.getEmail().trim()
            .toLowerCase(Locale.ROOT);

        if (userRepository.existsByEmailAndIdNot(email, id)) {
            throw new EmailAlreadyExistsException(
                email + " is already used"
            );
        }

        user.setEmail(email);

        if (req.getPassword() != null) {
            
            if (req.getConfirmPassword() == null) {
                throw new IllegalArgumentException(
                    "Confirmation password is required"
                );
            }

            if (!req.getPassword().equals(req.getConfirmPassword())) {
                throw new IllegalArgumentException(
                    "Passwords don\'t match"
                );
            }

            user.setPassword(passwordEncoder.encode(req.getPassword()));
        }
        
        return user; 
    }

    @Transactional
    public User updateUserRole(
        UUID id, 
        UpdateUserRoleRequest req
    ) {
        User user = userRepository.findByIdForUpdate(id)
            .orElseThrow(() ->
                new UserNotFoundException(
                    "User not found"
                )
            );

        user.setRole(req.getRole());

        return user;
    }

    @Transactional
    public User deactivateUser(
        UUID id 
    ) {
        User user = userRepository.findByIdForUpdate(id)
            .orElseThrow(() ->
                new UserNotFoundException(
                    "User not found"
                )
            );

        user.setEnabled(false);

        return user; 
    }

    @Transactional
    public User activetUser(
        UUID id 
    ) {
        User user = userRepository.findByIdForUpdate(id)
            .orElseThrow(() ->
                new UserNotFoundException(
                    "User not found"
                )
            );

        user.setEnabled(true);

        return user; 
    }
}
