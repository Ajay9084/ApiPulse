package com.example.ApiPulse.incident.dto.response;

import com.example.ApiPulse.incident.entity.IncidentStatus;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;

@Getter
@Builder
public class IncidentResponse {

	private Long id;
	private Long monitoringId;
	private Long endpointId;
	private String endpointName;
	private IncidentStatus status;
	private String failureMessage;
	private LocalDateTime startedAt;
	private LocalDateTime resolvedAt;
	private LocalDateTime createdAt;
}