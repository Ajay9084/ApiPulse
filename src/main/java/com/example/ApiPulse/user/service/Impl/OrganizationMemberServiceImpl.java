package com.example.ApiPulse.user.service.Impl;

import com.example.ApiPulse.common.exception.ForbiddenException;
import com.example.ApiPulse.common.exception.ResourceNotFoundException;
import com.example.ApiPulse.organization.repository.OrganizationRepository;
import com.example.ApiPulse.user.dto.response.OrganizationMemberResponse;
import com.example.ApiPulse.user.entity.User;
import com.example.ApiPulse.user.entity.UserOrganization;
import com.example.ApiPulse.user.mapper.OrganizationMemberMapper;
import com.example.ApiPulse.user.repository.UserOrganizationRepository;
import com.example.ApiPulse.user.repository.UserRepository;
import com.example.ApiPulse.user.service.OrganizationMemberService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class OrganizationMemberServiceImpl
		implements OrganizationMemberService {

	private final OrganizationRepository organizationRepository;

	private final UserOrganizationRepository userOrganizationRepository;

	private final UserRepository userRepository;

	private final OrganizationMemberMapper organizationMemberMapper;

	@Override
	public List<OrganizationMemberResponse> getMembers(
			Long organizationId) {

		// 1. Check whether organization exists
		if (!organizationRepository.existsById(organizationId)) {
			throw new ResourceNotFoundException(
					"Organization not found with id: " + organizationId
			);
		}

		// 2. Get currently authenticated user
		Authentication authentication =
				SecurityContextHolder
						.getContext()
						.getAuthentication();

		String email = authentication.getName();

		// 3. Find the authenticated user
		User user = userRepository
				.findByEmail(email)
				.orElseThrow(() ->
						new ResourceNotFoundException(
								"Authenticated user not found"
						)
				);

		// 4. Check whether the user belongs to this organization
		UserOrganization membership =
				userOrganizationRepository
						.findByUserIdAndOrganizationId(
								user.getId(),
								organizationId
						)
						.orElse(null);

		// 5. User is not a member → 403 Forbidden
		if (membership == null || !Boolean.TRUE.equals(membership.getActive())) {
			throw new ForbiddenException(
					"You do not have access to this organization"
			);
		}

		// 6. Get all members of the organization
		List<UserOrganization> memberships =
				userOrganizationRepository
						.findByOrganizationId(organizationId);

		// 7. Convert entities to response DTOs
		return memberships.stream()
				.map(organizationMemberMapper::toResponse)
				.toList();
	}
}