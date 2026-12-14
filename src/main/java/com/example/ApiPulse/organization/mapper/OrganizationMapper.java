package com.example.ApiPulse.organization.mapper;

import com.example.ApiPulse.organization.dto.request.CreateOrganizationRequest;
import com.example.ApiPulse.organization.dto.request.UpdateOrganizationRequest;
import com.example.ApiPulse.organization.dto.response.OrganizationResponse;
import com.example.ApiPulse.organization.entity.Organization;
import org.springframework.stereotype.Component;

@Component
public class OrganizationMapper {

	public Organization toEntity(CreateOrganizationRequest request) {

		return Organization.builder()
				.name(request.getName())
				.slug(request.getSlug())
				.email(request.getEmail())
				.website(request.getWebsite())
				.description(request.getDescription())
				.build();
	}

	public OrganizationResponse toResponse(Organization organization) {

		return OrganizationResponse.builder()
				.id(organization.getId())
				.name(organization.getName())
				.slug(organization.getSlug())
				.email(organization.getEmail())
				.website(organization.getWebsite())
				.description(organization.getDescription())
				.createdAt(organization.getCreatedAt())
				.updatedAt(organization.getUpdatedAt())
				.build();
	}


	public void updateEntity(
			Organization organization,
			UpdateOrganizationRequest request) {

		if (request.getName() != null) {
			organization.setName(request.getName());
		}

		if (request.getEmail() != null) {
			organization.setEmail(request.getEmail());
		}

		if (request.getWebsite() != null) {
			organization.setWebsite(request.getWebsite());
		}

		if (request.getDescription() != null) {
			organization.setDescription(request.getDescription());
		}

		if (request.getActive() != null) {
			organization.setActive(request.getActive());
		}
	}
}
