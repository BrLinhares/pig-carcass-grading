package com.brlinhares.carcassgrading.security;

import com.brlinhares.carcassgrading.exception.NotFoundException;
import com.brlinhares.carcassgrading.model.User;
import com.brlinhares.carcassgrading.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Component;

/** Resolves the logged-in user from the JWT of the current request. */
@Component
@RequiredArgsConstructor
public class CurrentUser {

    private final UserRepository users;

    public User get() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !(auth.getPrincipal() instanceof Jwt jwt)) {
            throw new IllegalStateException("No authenticated user");
        }
        Number id = jwt.getClaim(JwtService.USER_ID_CLAIM);
        return users.findById(id.longValue()).orElseThrow(() -> new NotFoundException("User", id));
    }
}
