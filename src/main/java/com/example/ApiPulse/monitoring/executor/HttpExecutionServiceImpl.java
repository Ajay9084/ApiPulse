package com.example.ApiPulse.monitoring.executor;

import com.example.ApiPulse.apiendpoint.entity.ApiEndpoint;
import com.example.ApiPulse.common.enums.HttpMethod;
import com.example.ApiPulse.monitoring.client.SecureHttpClient;
import com.example.ApiPulse.monitoring.client.SecureHttpClient.SecureHttpResponse;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Map;

@Service
@RequiredArgsConstructor
public class HttpExecutionServiceImpl
		implements HttpExecutionService {

	private final ObjectMapper objectMapper;
	private final SecureHttpClient secureHttpClient;

	@Override
	public HttpExecutionResult execute(ApiEndpoint endpoint) {

		long startTime = System.nanoTime();

		try {

			// Parse custom headers
			Map<String, String> headers =
					parseHeaders(endpoint.getHeaders());

			// Preserve existing request body behavior
			String requestBody = endpoint.getRequestBody();

			HttpMethod method = endpoint.getMethod();

			if (method == HttpMethod.GET
					|| method == HttpMethod.DELETE) {
				requestBody = null;
			}

			// Execute through SSRF-protected HTTP client
			SecureHttpResponse response =
					secureHttpClient.execute(
							method.name(),
							endpoint.getUrl(),
							headers,
							requestBody,
							endpoint.getTimeout()
					);

			long responseTime =
					(System.nanoTime() - startTime) / 1_000_000;

			boolean success =
					response.statusCode()
							== endpoint.getExpectedStatusCode();

			return HttpExecutionResult.builder()
					.statusCode(response.statusCode())
					.responseTime(responseTime)
					.success(success)
					.errorMessage(
							success
									? null
									: "Expected status code "
									+ endpoint.getExpectedStatusCode()
									+ " but received "
									+ response.statusCode()
					)
					.build();

		} catch (Exception exception) {

			long responseTime =
					(System.nanoTime() - startTime) / 1_000_000;

			return HttpExecutionResult.builder()
					.statusCode(null)
					.responseTime(responseTime)
					.success(false)
					.errorMessage(
							"Request failed: "
									+ exception.getMessage()
					)
					.build();
		}
	}

	private Map<String, String> parseHeaders(String headersJson)
			throws Exception {

		if (headersJson == null || headersJson.isBlank()) {
			return Map.of();
		}

		return objectMapper.readValue(
				headersJson,
				new TypeReference<Map<String, String>>() {
				}
		);
	}
}
