package com.example.ApiPulse.monitoring.executor;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class HttpExecutionResult {

	private Integer statusCode;

	private Long responseTime;

	private Boolean success;

	private String errorMessage;
}