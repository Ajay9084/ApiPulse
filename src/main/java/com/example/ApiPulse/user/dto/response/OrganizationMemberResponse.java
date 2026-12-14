package com.example.ApiPulse.user.dto.response;

import com.example.ApiPulse.common.enums.Role;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class OrganizationMemberResponse {

	private Long userId;

	private Long organizationId;

	private String firstName;

	private String lastName;

	private String email;

	private Role role;

	private Boolean active;
}