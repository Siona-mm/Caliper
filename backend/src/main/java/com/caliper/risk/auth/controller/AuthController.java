package com.caliper.risk.auth.controller;

import com.caliper.risk.auth.dto.LoginRequest;
import com.caliper.risk.auth.dto.LoginResponse;
import com.caliper.risk.auth.dto.ProfileResponse;
import com.caliper.risk.auth.service.AuthService;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/login")
    public LoginResponse login(
            @RequestBody LoginRequest request
    ) {
        return authService.login(request);
    }

    @GetMapping("/me")
    public ProfileResponse profile(Authentication authentication) {
        return authService.profile(authentication.getName());
    }
}
