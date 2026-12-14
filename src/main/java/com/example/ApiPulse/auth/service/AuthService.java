package com.example.ApiPulse.auth.service;

import com.example.ApiPulse.auth.dto.request.LoginRequest;
import com.example.ApiPulse.auth.dto.response.LoginResponse;

public interface AuthService {

	LoginResponse login(LoginRequest request);
}
