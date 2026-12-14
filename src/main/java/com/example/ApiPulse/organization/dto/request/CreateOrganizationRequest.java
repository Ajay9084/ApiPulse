package com.example.ApiPulse.organization.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CreateOrganizationRequest {

	@NotBlank(message = "Organization name is required")
	@Size(max = 100)
	private String name;

	@NotBlank(message = "Slug is required")
	@Size(max = 100)
	private String slug;

	@NotBlank(message = "Email is required")
	@Email(message = "Invalid email format")
	@Size(max = 150)
	private String email;

	@Size(max = 255)
	private String website;

	@Size(max = 500)
	private String description;
}
