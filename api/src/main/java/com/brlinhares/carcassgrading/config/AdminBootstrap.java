package com.brlinhares.carcassgrading.config;

import com.brlinhares.carcassgrading.model.Role;
import com.brlinhares.carcassgrading.model.User;
import com.brlinhares.carcassgrading.repository.UserRepository;
import java.time.OffsetDateTime;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

/**
 * Creates the first administrator from ADMIN_EMAIL and ADMIN_PASSWORD when the database has no
 * users yet. The password is never stored in the code or in the migrations.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class AdminBootstrap implements ApplicationRunner {

    private final AppProperties properties;
    private final UserRepository users;
    private final PasswordEncoder passwordEncoder;

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        AppProperties.Bootstrap bootstrap = properties.bootstrap();
        if (users.count() > 0) {
            return;
        }
        if (bootstrap == null || !StringUtils.hasText(bootstrap.adminEmail())
                || !StringUtils.hasText(bootstrap.adminPassword())) {
            log.warn("No users found. Set ADMIN_EMAIL and ADMIN_PASSWORD to create the first administrator.");
            return;
        }
        User admin = new User();
        admin.setName(StringUtils.hasText(bootstrap.adminName()) ? bootstrap.adminName() : "Administrador");
        admin.setEmail(bootstrap.adminEmail().trim().toLowerCase());
        admin.setPasswordHash(passwordEncoder.encode(bootstrap.adminPassword()));
        admin.setRole(Role.ADMIN);
        admin.setActive(true);
        admin.setCreatedAt(OffsetDateTime.now());
        users.save(admin);
        log.info("First administrator created: {}", admin.getEmail());
    }
}
