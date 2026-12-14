package com.example.ApiPulse.monitoring.dto.response;

import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;

@Getter
@Builder
public class MonitoringResponse {

	private Long id;

	private Long endpointId;

	private String endpointName;

	private Integer intervalMinutes;

	private Boolean active;

	private LocalDateTime createdAt;

	private LocalDateTime updatedAt;
}