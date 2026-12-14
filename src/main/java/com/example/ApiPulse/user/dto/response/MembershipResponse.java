package com.example.ApiPulse.user.dto.response;

import com.example.ApiPulse.common.enums.Role;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class MembershipResponse {

	private Long organizationId;

	private String organizationName;

	private Role role;

	private Boolean active;
}