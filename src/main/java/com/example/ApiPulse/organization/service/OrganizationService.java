package com.example.ApiPulse.organization.service;

import com.example.ApiPulse.organization.dto.request.CreateOrganizationRequest;
import com.example.ApiPulse.organization.dto.request.UpdateOrganizationRequest;
import com.example.ApiPulse.organization.dto.response.OrganizationResponse;

import java.util.List;

public interface OrganizationService {

	OrganizationResponse createOrganization(CreateOrganizationRequest request);

	OrganizationResponse getOrganizationById(Long id);

	List<OrganizationResponse> getAllOrganization();

	OrganizationResponse updateOrganization(Long id, UpdateOrganizationRequest request);

	void deleteOrganization(Long id);
}
