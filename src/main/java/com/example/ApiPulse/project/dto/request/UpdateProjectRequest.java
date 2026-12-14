package com.example.ApiPulse.project.dto.request;

import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class UpdateProjectRequest {

	@Size(max = 150)
	private String name;

	@Size(max = 500)
	private String description;

	private Boolean active;
}