package com.example.ApiPulse.apiendpoint.dto.request;

import com.example.ApiPulse.common.enums.HttpMethod;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CreateApiEndpointRequest {

	@NotBlank(message = "Endpoint name is required")
	@Size(max = 100, message = "Endpoint name must not exceed 100 characters")
	private String name;

	@NotBlank(message = "URL is required")
	@Size(max = 500, message = "URL must not exceed 500 characters")
	private String url;

	@NotNull(message = "HTTP method is required")
	private HttpMethod method;

	private String headers;

	private String requestBody;

	@NotNull(message = "Expected status code is required")
	@Min(value = 100, message = "Expected status code must be at least 100")
	@Max(value = 599, message = "Expected status code must not exceed 599")
	private Integer expectedStatusCode;

	@NotNull(message = "Timeout is required")
	@Min(value = 100, message = "Timeout must be at least 100 milliseconds")
	private Integer timeout;
}