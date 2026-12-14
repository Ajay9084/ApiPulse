package com.example.ApiPulse.user.service.Impl;

import com.example.ApiPulse.common.exception.DuplicateResourceException;
import com.example.ApiPulse.common.exception.ResourceNotFoundException;
import com.example.ApiPulse.organization.entity.Organization;
import com.example.ApiPulse.organization.repository.OrganizationRepository;
import com.example.ApiPulse.user.dto.request.CreateUserRequest;
import com.example.ApiPulse.user.dto.request.UpdateUserRequest;
import com.example.ApiPulse.user.dto.response.MembershipResponse;
import com.example.ApiPulse.user.dto.response.UserResponse;
import com.example.ApiPulse.user.entity.User;
import com.example.ApiPulse.user.entity.UserOrganization;
import com.example.ApiPulse.user.mapper.UserMapper;
import com.example.ApiPulse.user.repository.UserOrganizationRepository;
import com.example.ApiPulse.user.repository.UserRepository;
import com.example.ApiPulse.user.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class UserServiceImpl implements UserService {

	private final UserRepository userRepository;
	private final OrganizationRepository organizationRepository;
	private final UserOrganizationRepository userOrganizationRepository;
	private final UserMapper userMapper;
	private final PasswordEncoder passwordEncoder;

	@Override
	public UserResponse createUser(CreateUserRequest request) {


		if (userRepository.existsByEmail(request.getEmail())) {
			throw new DuplicateResourceException(
					"User email already exists"
			);
		}


		Organization organization = organizationRepository
				.findById(request.getOrganizationId())
				.orElseThrow(() ->
						new ResourceNotFoundException(
								"Organization not found with id: "
										+ request.getOrganizationId()
						)
				);


		User user = userMapper.toEntity(request);

		user.setPassword(
				passwordEncoder.encode(request.getPassword())
		);

		User savedUser = userRepository.save(user);

		// 4. Create user-organization membership
		UserOrganization membership = UserOrganization.builder()
				.user(savedUser)
				.organization(organization)
				.role(request.getRole())
				.active(true)
				.build();

		userOrganizationRepository.save(membership);

		// 5. Return user response
		return userMapper.toResponse(savedUser);
	}

	@Override
	@Transactional(readOnly = true)
	public UserResponse getUserById(Long id) {

		User user = userRepository.findById(id)
				.orElseThrow(() ->
						new ResourceNotFoundException(
								"User not found with id: " + id
						)
				);

		return userMapper.toResponse(user);
	}

	@Override
	@Transactional(readOnly = true)
	public List<UserResponse> getAllUsers() {

		return userRepository.findAll()
				.stream()
				.map(userMapper::toResponse)
				.toList();
	}

	@Override
	@Transactional(readOnly = true)
	public List<MembershipResponse> getUserOrganizations(
			Long userId) {

		if (!userRepository.existsById(userId)) {
			throw new ResourceNotFoundException(
					"User not found with id: " + userId
			);
		}

		return userOrganizationRepository
				.findByUserId(userId)
				.stream()
				.map(membership ->
						MembershipResponse.builder()
								.organizationId(
										membership
												.getOrganization()
												.getId()
								)
								.organizationName(
										membership
												.getOrganization()
												.getName()
								)
								.role(membership.getRole())
								.active(membership.getActive())
								.build()
				)
				.toList();
	}

	@Override
	@Transactional(readOnly = true)
	public List<UserResponse> getUsersByOrganization(
			Long organizationId) {

		if (!organizationRepository.existsById(organizationId)) {
			throw new ResourceNotFoundException(
					"Organization not found with id: "
							+ organizationId
			);
		}

		return userOrganizationRepository
				.findByOrganizationId(organizationId)
				.stream()
				.map(UserOrganization::getUser)
				.map(userMapper::toResponse)
				.toList();
	}

	@Override
	public UserResponse updateUser(
			Long id,
			UpdateUserRequest request) {

		User user = userRepository.findById(id)
				.orElseThrow(() ->
						new ResourceNotFoundException(
								"User not found with id: " + id
						)
				);

		if (request.getEmail() != null
				&& !request.getEmail()
				.equalsIgnoreCase(user.getEmail())
				&& userRepository.existsByEmail(
				request.getEmail())) {

			throw new DuplicateResourceException(
					"User email already exists"
			);
		}

		userMapper.updateEntity(user, request);

		return userMapper.toResponse(user);
	}

	@Override
	public void deleteUser(Long id) {

		User user = userRepository.findById(id)
				.orElseThrow(() ->
						new ResourceNotFoundException(
								"User not found with id: " + id
						)
				);

		userRepository.delete(user);
	}
}