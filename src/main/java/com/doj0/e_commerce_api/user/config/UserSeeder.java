package com.doj0.e_commerce_api.user.config;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import com.doj0.e_commerce_api.user.entity.User;
import com.doj0.e_commerce_api.user.enums.Role;
import com.doj0.e_commerce_api.user.repository.UserRepository;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Component
@ConditionalOnProperty(
    prefix = "app.seed",
    name = "enabled",
    havingValue = "true"
)
@RequiredArgsConstructor
@Slf4j
public class UserSeeder implements CommandLineRunner {

    private static final String DEFAULT_PASSWORD = "testPass";

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        seedUser(
            "admin@dojo.com",
            "Admin",
            "User",
            Role.ADMIN
        );

        seedUser(
            "inventory.manager@dojo.com",
            "Inventory",
            "Manager",
            Role.INVENTORY_MANAGER
        );
    }

    private void seedUser(
        String email,
        String firstName,
        String lastName,
        Role role
    ) {
        if (userRepository.existsByEmail(email)) {
            log.info(
                "Skipping seed user {} because it already exists",
                email
            );
            return;
        }

        User user = new User();

        user.setEmail(email);
        user.setPassword(passwordEncoder.encode(DEFAULT_PASSWORD));
        user.setFirstName(firstName);
        user.setLastName(lastName);
        user.setRole(role);
        user.setEnabled(true);

        userRepository.save(user);

        log.info("Seeded {} user {}", role, email);
    }
}
