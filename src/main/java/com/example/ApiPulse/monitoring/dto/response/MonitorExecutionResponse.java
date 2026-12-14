package com.example.ApiPulse.monitoring.dto.response;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class MonitorExecutionResponse {

	private Long endpointId;

	private Integer statusCode;

	private Long responseTime;

	private Boolean success;

	private String errorMessage;
}