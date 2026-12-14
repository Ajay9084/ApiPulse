package com.example.ApiPulse.auth.service;

import com.example.ApiPulse.auth.dto.request.LoginRequest;
import com.example.ApiPulse.auth.dto.response.LoginResponse;
import com.example.ApiPulse.auth.security.CustomUserDetails;
import com.example.ApiPulse.auth.security.JwtService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

	private final AuthenticationManager authenticationManager;
	private final JwtService jwtService;

	@Override
	public LoginResponse login(LoginRequest request) {

		Authentication authentication =
				authenticationManager.authenticate(
						new UsernamePasswordAuthenticationToken(
								request.getEmail(),
								request.getPassword()
						)
				);

		CustomUserDetails userDetails =
				(CustomUserDetails) authentication.getPrincipal();

		String token =
				jwtService.generateToken(userDetails);

		return LoginResponse.builder()
				.accessToken(token)
				.tokenType("Bearer")
				.expiresIn(jwtService.getJwtExpiration())
				.build();
	}
}