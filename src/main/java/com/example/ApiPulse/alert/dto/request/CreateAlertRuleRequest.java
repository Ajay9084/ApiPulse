package com.example.ApiPulse.alert.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CreateAlertRuleRequest {

	@NotNull
	@Positive
	private Long monitoringId;

	@NotBlank
	@Email
	private String recipient;

	private Boolean enabled = true;

	private Boolean notifyOnRecovery = true;
}