package com.example.ApiPulse.auth.security;

import com.example.ApiPulse.common.response.ApiResponse;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.stereotype.Component;

import java.io.IOException;


@Component
public class CustomAuthenticationEntryPoint implements AuthenticationEntryPoint {

	private final ObjectMapper objectMapper;

	public CustomAuthenticationEntryPoint(ObjectMapper objectMapper) {
		this.objectMapper = objectMapper;
	}

	@Override
	public void commence(
			HttpServletRequest request,
			HttpServletResponse response,
			AuthenticationException authenticationException)
			throws IOException {

		ApiResponse<Object> apiResponse = ApiResponse.builder()
				.success(false)
				.message("Authentication required or token is invalid")
				.data(null)
				.build();

		response.setStatus(HttpStatus.UNAUTHORIZED.value());
		response.setContentType("application/json");

		response.getWriter().write(
				objectMapper.writeValueAsString(apiResponse)
		);
	}
}
