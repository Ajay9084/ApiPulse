package com.example.ApiPulse.apiendpoint.service.Impl;

import com.example.ApiPulse.apiendpoint.dto.request.CreateApiEndpointRequest;
import com.example.ApiPulse.apiendpoint.dto.request.UpdateApiEndpointRequest;
import com.example.ApiPulse.apiendpoint.dto.response.ApiEndpointResponse;
import com.example.ApiPulse.apiendpoint.entity.ApiEndpoint;
import com.example.ApiPulse.apiendpoint.mapper.ApiEndpointMapper;
import com.example.ApiPulse.apiendpoint.repository.ApiEndpointRepository;
import com.example.ApiPulse.apiendpoint.service.ApiEndpointService;
import com.example.ApiPulse.common.exception.DuplicateResourceException;
import com.example.ApiPulse.common.exception.ForbiddenException;
import com.example.ApiPulse.common.exception.ResourceNotFoundException;
import com.example.ApiPulse.common.security.UrlSecurityValidator;
import com.example.ApiPulse.organization.entity.Organization;
import com.example.ApiPulse.organization.repository.OrganizationRepository;
import com.example.ApiPulse.project.entity.Project;
import com.example.ApiPulse.project.repository.ProjectRepository;
import com.example.ApiPulse.user.entity.User;
import com.example.ApiPulse.user.entity.UserOrganization;
import com.example.ApiPulse.user.repository.UserOrganizationRepository;
import com.example.ApiPulse.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class ApiEndpointServiceImpl implements ApiEndpointService {

	private final ApiEndpointRepository apiEndpointRepository;
	private final ProjectRepository projectRepository;
	private final OrganizationRepository organizationRepository;
	private final UserRepository userRepository;
	private final UserOrganizationRepository userOrganizationRepository;
	private final ApiEndpointMapper apiEndpointMapper;
	private final UrlSecurityValidator urlSecurityValidator;

	@Override
	public ApiEndpointResponse createEndpoint(
			Long projectId,
			CreateApiEndpointRequest request) {

		Project project = getProject(projectId);

		validateProjectAccess(project);

		urlSecurityValidator.validateUrl(request.getUrl());

		if (apiEndpointRepository.existsByProjectIdAndName(
				projectId,
				request.getName())) {

			throw new DuplicateResourceException(
					"Endpoint already exists in this project"
			);
		}

		ApiEndpoint endpoint =
				apiEndpointMapper.toEntity(request);

		endpoint.setProject(project);

		ApiEndpoint savedEndpoint =
				apiEndpointRepository.save(endpoint);


		return apiEndpointMapper.toResponse(savedEndpoint);
	}

	@Override
	@Transactional(readOnly = true)
	public List<ApiEndpointResponse> getEndpointsByProject(
			Long projectId) {

		Project project = getProject(projectId);

		validateProjectAccess(project);

		return apiEndpointRepository
				.findByProjectId(projectId)
				.stream()
				.map(apiEndpointMapper::toResponse)
				.toList();
	}

	@Override
	@Transactional(readOnly = true)
	public ApiEndpointResponse getEndpointById(
			Long endpointId) {

		ApiEndpoint endpoint = getEndpoint(endpointId);

		validateProjectAccess(endpoint.getProject());

		return apiEndpointMapper.toResponse(endpoint);
	}

	@Override
	public ApiEndpointResponse updateEndpoint(
			Long endpointId,
			UpdateApiEndpointRequest request) {

		ApiEndpoint endpoint = getEndpoint(endpointId);

		validateProjectAccess(endpoint.getProject());

		if (request.getUrl() != null) {
			urlSecurityValidator.validateUrl(request.getUrl());
		}

		if (request.getName() != null
				&& !request.getName()
				.equalsIgnoreCase(endpoint.getName())) {

			if (apiEndpointRepository
					.existsByProjectIdAndNameAndIdNot(
							endpoint.getProject().getId(),
							request.getName(),
							endpointId)) {

				throw new DuplicateResourceException(
						"Endpoint already exists in this project"
				);
			}
		}

		apiEndpointMapper.updateEntity(
				endpoint,
				request
		);

		return apiEndpointMapper.toResponse(endpoint);
	}

	@Override
	public void deleteEndpoint(Long endpointId) {

		ApiEndpoint endpoint = getEndpoint(endpointId);

		validateProjectAccess(endpoint.getProject());

		apiEndpointRepository.delete(endpoint);
	}

	private Project getProject(Long projectId) {

		return projectRepository.findById(projectId)
				.orElseThrow(() ->
						new ResourceNotFoundException(
								"Project not found with id: "
										+ projectId
						)
				);
	}

	private ApiEndpoint getEndpoint(Long endpointId) {

		return apiEndpointRepository.findById(endpointId)
				.orElseThrow(() ->
						new ResourceNotFoundException(
								"Endpoint not found with id: "
										+ endpointId
						)
				);
	}

	private void validateProjectAccess(Project project) {

		Organization organization =
				project.getOrganization();

		if (!organizationRepository.existsById(
				organization.getId())) {

			throw new ResourceNotFoundException(
					"Organization not found with id: "
							+ organization.getId()
			);
		}

		Authentication authentication =
				SecurityContextHolder
						.getContext()
						.getAuthentication();

		if (authentication == null
				|| !authentication.isAuthenticated()) {

			throw new ForbiddenException(
					"You do not have access to this organization"
			);
		}

		String email = authentication.getName();

		User user = userRepository
				.findByEmail(email)
				.orElseThrow(() ->
						new ResourceNotFoundException(
								"Authenticated user not found"
						)
				);

		UserOrganization membership =
				userOrganizationRepository
						.findByUserIdAndOrganizationId(
								user.getId(),
								organization.getId()
						)
						.orElse(null);

		if (membership == null
				|| !Boolean.TRUE.equals(
				membership.getActive())) {

			throw new ForbiddenException(
					"You do not have access to this organization"
			);
		}
	}
}