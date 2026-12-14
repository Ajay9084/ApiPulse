package com.example.ApiPulse.analytics.dto;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class EndpointPerformanceDTO {

	private Long endpointId;
	private String endpointName;
	private String url;
	private String method;

	private Long totalChecks;
	private Long successfulChecks;
	private Long failedChecks;

	private Double uptimePercentage;
	private Double averageResponseTime;
}