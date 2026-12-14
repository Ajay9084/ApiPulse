package com.example.ApiPulse.monitoringresult.dto.response;

import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;

@Getter
@Builder
public class MonitoringResultResponse {

	private Long id;

	private Long monitoringId;

	private Long endpointId;

	private String endpointName;

	private Integer statusCode;

	private Long responseTime;

	private Boolean success;

	private String errorMessage;

	private LocalDateTime checkedAt;
}