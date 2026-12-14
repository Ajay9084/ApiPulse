package com.example.ApiPulse.project.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CreateProjectRequest {

	@NotNull
	private Long organizationId;

	@NotBlank
	@Size(max = 150)
	private String name;

	@Size(max = 500)
	private String description;
}