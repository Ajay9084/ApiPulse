package com.example.ApiPulse.user.mapper;

import com.example.ApiPulse.user.dto.response.OrganizationMemberResponse;
import com.example.ApiPulse.user.entity.UserOrganization;
import org.springframework.stereotype.Component;

@Component
public class OrganizationMemberMapper {

	public OrganizationMemberResponse toResponse(
			UserOrganization membership) {

		return OrganizationMemberResponse.builder()
				.userId(membership.getUser().getId())
				.organizationId(membership.getOrganization().getId())
				.firstName(membership.getUser().getFirstName())
				.lastName(membership.getUser().getLastName())
				.email(membership.getUser().getEmail())
				.role(membership.getRole())
				.active(membership.getActive())
				.build();
	}
}