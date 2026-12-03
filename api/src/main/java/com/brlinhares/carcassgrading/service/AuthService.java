package com.brlinhares.carcassgrading.service;

import com.brlinhares.carcassgrading.dto.AuthDto;
import com.brlinhares.carcassgrading.model.User;
import com.brlinhares.carcassgrading.repository.UserRepository;
import com.brlinhares.carcassgrading.security.JwtService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final AuthenticationManager authenticationManager;
    private final UserRepository users;
    private final JwtService jwtService;

    public AuthDto.LoginResponse login(AuthDto.LoginRequest request) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.email(), request.password()));
        User user = users.findByEmailIgnoreCase(request.email())
                .orElseThrow(() -> new BadCredentialsException("Invalid credentials"));
        JwtService.IssuedToken token = jwtService.issue(user);
        return new AuthDto.LoginResponse(token.token(), token.expiresAt(), user.getId(), user.getName(),
                user.getRole());
    }
}
