package com.example.ApiPulse.apiendpoint.mapper;

import com.example.ApiPulse.apiendpoint.dto.request.CreateApiEndpointRequest;
import com.example.ApiPulse.apiendpoint.dto.request.UpdateApiEndpointRequest;
import com.example.ApiPulse.apiendpoint.dto.response.ApiEndpointResponse;
import com.example.ApiPulse.apiendpoint.entity.ApiEndpoint;
import org.springframework.stereotype.Component;

@Component
public class ApiEndpointMapper {

	public ApiEndpoint toEntity(
			CreateApiEndpointRequest request) {

		return ApiEndpoint.builder()
				.name(request.getName())
				.url(request.getUrl())
				.method(request.getMethod())
				.headers(request.getHeaders())
				.requestBody(request.getRequestBody())
				.expectedStatusCode(request.getExpectedStatusCode())
				.timeout(request.getTimeout())
				.active(true)
				.build();
	}


	public ApiEndpointResponse toResponse(
			ApiEndpoint endpoint) {

		return ApiEndpointResponse.builder()
				.id(endpoint.getId())
				.projectId(endpoint.getProject().getId())
				.name(endpoint.getName())
				.url(endpoint.getUrl())
				.method(endpoint.getMethod())
				.headers(endpoint.getHeaders())
				.requestBody(endpoint.getRequestBody())
				.expectedStatusCode(endpoint.getExpectedStatusCode())
				.timeout(endpoint.getTimeout())
				.active(endpoint.getActive())
				.build();
	}


	public void updateEntity(
			ApiEndpoint endpoint,
			UpdateApiEndpointRequest request) {

		if (request.getName() != null) {
			endpoint.setName(request.getName());
		}

		if (request.getUrl() != null) {
			endpoint.setUrl(request.getUrl());
		}

		if (request.getMethod() != null) {
			endpoint.setMethod(request.getMethod());
		}

		if (request.getHeaders() != null) {
			endpoint.setHeaders(request.getHeaders());
		}

		if (request.getRequestBody() != null) {
			endpoint.setRequestBody(request.getRequestBody());
		}

		if (request.getExpectedStatusCode() != null) {
			endpoint.setExpectedStatusCode(
					request.getExpectedStatusCode()
			);
		}

		if (request.getTimeout() != null) {
			endpoint.setTimeout(request.getTimeout());
		}

		if (request.getActive() != null) {
			endpoint.setActive(request.getActive());
		}
	}
}