package com.example.ApiPulse.project.dto.response;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class ProjectResponse {

	private Long id;

	private Long organizationId;

	private String name;

	private String description;

	private Boolean active;
}