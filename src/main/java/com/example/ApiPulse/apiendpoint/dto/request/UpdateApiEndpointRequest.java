package com.example.ApiPulse.apiendpoint.dto.request;

import com.example.ApiPulse.common.enums.HttpMethod;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class UpdateApiEndpointRequest {

	@Size(max = 100, message = "Endpoint name must not exceed 100 characters")
	private String name;

	@Size(max = 500, message = "URL must not exceed 500 characters")
	private String url;

	private HttpMethod method;

	private String headers;

	private String requestBody;

	@Min(value = 100, message = "Expected status code must be at least 100")
	@Max(value = 599, message = "Expected status code must not exceed 599")
	private Integer expectedStatusCode;

	@Min(value = 100, message = "Timeout must be at least 100 milliseconds")
	private Integer timeout;

	private Boolean active;
}