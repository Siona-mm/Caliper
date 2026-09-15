package com.caliper.risk.auth.service;

import com.caliper.risk.auth.dto.LoginRequest;
import com.caliper.risk.auth.dto.LoginResponse;
import com.caliper.risk.auth.dto.ProfileResponse;

public interface AuthService {

    LoginResponse login(LoginRequest request);
    ProfileResponse profile(String email);
}
