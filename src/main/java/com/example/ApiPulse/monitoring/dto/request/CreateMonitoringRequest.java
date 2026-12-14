package com.example.ApiPulse.monitoring.dto.request;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CreateMonitoringRequest {

	@NotNull(message = "Interval is required")
	@Min(
			value = 1,
			message = "Interval must be at least 1 minute"
	)
	@Max(
			value = 1440,
			message = "Interval must not exceed 1440 minutes"
	)
	private Integer intervalMinutes;
}