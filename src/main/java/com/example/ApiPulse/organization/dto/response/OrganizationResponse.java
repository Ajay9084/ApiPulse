package com.example.ApiPulse.organization.dto.response;

import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;

@Getter
@Builder
public class OrganizationResponse {

	private Long id;

	private String name;

	private String slug;

	private String email;

	private String website;

	private String description;

	private Boolean active;

	private LocalDateTime createdAt;

	private LocalDateTime updatedAt;
}
