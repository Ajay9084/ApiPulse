package com.example.ApiPulse.user.service;

import com.example.ApiPulse.user.dto.response.OrganizationMemberResponse;

import java.util.List;

public interface OrganizationMemberService {

	List<OrganizationMemberResponse> getMembers(Long organizationId);
}
