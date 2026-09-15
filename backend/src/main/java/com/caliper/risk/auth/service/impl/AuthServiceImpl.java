package com.caliper.risk.auth.service.impl;

import com.caliper.risk.auth.dto.LoginRequest;
import com.caliper.risk.auth.dto.LoginResponse;
import com.caliper.risk.auth.dto.ProfileResponse;
import com.caliper.risk.auth.model.AppUser;
import com.caliper.risk.auth.repository.AppUserRepository;
import com.caliper.risk.auth.security.JwtService;
import com.caliper.risk.auth.service.AuthService;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.Locale;

@Service
public class AuthServiceImpl implements AuthService {

    private final AppUserRepository appUserRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthServiceImpl(
            AppUserRepository appUserRepository,
            PasswordEncoder passwordEncoder,
            JwtService jwtService
    ) {
        this.appUserRepository = appUserRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    @Override
    public LoginResponse login(LoginRequest request) {
        if (
                request == null
                || request.email() == null
                || request.email().isBlank()
                || request.password() == null
                || request.password().isBlank()
        ) {
            throw unauthorized();
        }

        String email = request.email()
                .trim()
                .toLowerCase(Locale.ROOT);

        AppUser user = appUserRepository
                .findByEmail(email)
                .orElseThrow(this::unauthorized);

        if (!user.isActive()) {
            throw unauthorized();
        }

        boolean passwordMatches = passwordEncoder.matches(
                request.password(),
                user.getPasswordHash()
        );

        if (!passwordMatches) {
            throw unauthorized();
        }

        JwtService.GeneratedToken token =
                jwtService.generateToken(user);

        return new LoginResponse(
                token.value(),
                token.expiresAt(),
                user.getEmail(),
                user.getRole()
        );
    }

    @Override
    public ProfileResponse profile(String email) {
        AppUser user = appUserRepository.findByEmail(email).orElseThrow(this::unauthorized);
        if (!user.isActive()) throw unauthorized();
        return new ProfileResponse(user.getEmail(), user.getRole(), true);
    }

    private ResponseStatusException unauthorized() {
        return new ResponseStatusException(
                HttpStatus.UNAUTHORIZED,
                "Invalid email or password"
        );
    }
}
