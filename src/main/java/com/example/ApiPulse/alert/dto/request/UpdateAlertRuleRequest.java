package com.example.ApiPulse.alert.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class UpdateAlertRuleRequest {

	@NotBlank
	@Email
	private String recipient;

	private Boolean enabled;

	private Boolean notifyOnRecovery;
}