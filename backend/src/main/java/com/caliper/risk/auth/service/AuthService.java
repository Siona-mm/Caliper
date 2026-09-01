package com.caliper.risk.auth.service;

import com.caliper.risk.auth.dto.LoginRequest;
import com.caliper.risk.auth.dto.LoginResponse;

public interface AuthService {

    LoginResponse login(LoginRequest request);
}