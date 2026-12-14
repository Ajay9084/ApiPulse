package com.example.ApiPulse.organization.service.Impl;

import com.example.ApiPulse.common.enums.Role;
import com.example.ApiPulse.common.exception.DuplicateResourceException;
import com.example.ApiPulse.common.exception.ResourceNotFoundException;
import com.example.ApiPulse.organization.dto.request.CreateOrganizationRequest;
import com.example.ApiPulse.organization.dto.request.UpdateOrganizationRequest;
import com.example.ApiPulse.organization.dto.response.OrganizationResponse;
import com.example.ApiPulse.organization.entity.Organization;
import com.example.ApiPulse.organization.mapper.OrganizationMapper;
import com.example.ApiPulse.organization.repository.OrganizationRepository;
import com.example.ApiPulse.organization.service.OrganizationService;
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
public class OrganizationServiceImpl implements OrganizationService {

	private final OrganizationRepository organizationRepository;

	private final OrganizationMapper organizationMapper;

	private final UserRepository userRepository;

	private final UserOrganizationRepository userOrganizationRepository;

	@Override
	public OrganizationResponse createOrganization(
			CreateOrganizationRequest request) {

		if (organizationRepository.existsBySlug(request.getSlug())) {
			throw new DuplicateResourceException(
					"Organization slug already exists"
			);
		}

		if (organizationRepository.existsByEmail(request.getEmail())) {
			throw new DuplicateResourceException(
					"Organization Email already exists"
			);
		}

		// Get currently authenticated user
		Authentication authentication =
				SecurityContextHolder
						.getContext()
						.getAuthentication();

		String email = authentication.getName();

		User user = userRepository.findByEmail(email)
				.orElseThrow(() ->
						new ResourceNotFoundException(
								"Authenticated user not found"
						)
				);

		// Create organization
		Organization organization =
				organizationMapper.toEntity(request);

		Organization savedOrganization =
				organizationRepository.save(organization);

		// Create membership
		UserOrganization membership =
				UserOrganization.builder()
						.user(user)
						.organization(savedOrganization)
						.role(Role.OWNER)
						.active(true)
						.build();

		userOrganizationRepository.save(membership);

		return organizationMapper.toResponse(
				savedOrganization
		);
	}

	@Override
	@Transactional(readOnly = true)
	public OrganizationResponse getOrganizationById(Long id) {

		Organization organization =
				organizationRepository.findById(id)
						.orElseThrow(() ->
								new ResourceNotFoundException(
										"Organization not found with id: "
												+ id
								)
						);

		return organizationMapper.toResponse(organization);
	}

	@Override
	@Transactional(readOnly = true)
	public List<OrganizationResponse> getAllOrganization() {

		List<Organization> organizations =
				organizationRepository.findAll();

		return organizations.stream()
				.map(organizationMapper::toResponse)
				.toList();
	}

	@Override
	public OrganizationResponse updateOrganization(
			Long id,
			UpdateOrganizationRequest request) {

		Organization organization =
				organizationRepository.findById(id)
						.orElseThrow(() ->
								new ResourceNotFoundException(
										"Organization not found with id: "
												+ id
								)
						);

		if (request.getEmail() != null
				&& !request.getEmail()
				.equalsIgnoreCase(organization.getEmail())
				&& organizationRepository.existsByEmail(
				request.getEmail())) {

			throw new DuplicateResourceException(
					"Organization email already exists"
			);
		}

		organizationMapper.updateEntity(
				organization,
				request
		);

		Organization updatedOrganization =
				organizationRepository.save(organization);

		return organizationMapper.toResponse(
				updatedOrganization
		);
	}

	@Override
	public void deleteOrganization(Long id) {

		Organization organization =
				organizationRepository.findById(id)
						.orElseThrow(() ->
								new ResourceNotFoundException(
										"Organization not found with id: "
												+ id
								)
						);

		organizationRepository.delete(organization);
	}
}