package com.example.ApiPulse.user.service;

import com.example.ApiPulse.user.dto.request.CreateUserRequest;
import com.example.ApiPulse.user.dto.request.UpdateUserRequest;
import com.example.ApiPulse.user.dto.response.MembershipResponse;
import com.example.ApiPulse.user.dto.response.UserResponse;

import java.util.List;

public interface UserService {

	UserResponse createUser(CreateUserRequest request);

	UserResponse getUserById(Long id);

	List<UserResponse> getAllUsers();

	List<MembershipResponse> getUserOrganizations(Long userId);

	List<UserResponse> getUsersByOrganization(Long organizationId);

	UserResponse updateUser(
			Long id,
			UpdateUserRequest request
	);

	void deleteUser(Long id);
}