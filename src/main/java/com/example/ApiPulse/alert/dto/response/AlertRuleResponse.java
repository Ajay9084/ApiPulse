package com.example.ApiPulse.alert.dto.response;

import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;

@Getter
@Builder
public class AlertRuleResponse {

	private Long id;

	private Long monitoringId;

	private String recipient;

	private Boolean enabled;

	private Boolean notifyOnRecovery;

	private LocalDateTime createdAt;

	private LocalDateTime updatedAt;
}