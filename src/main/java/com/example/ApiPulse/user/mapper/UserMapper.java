package com.example.ApiPulse.user.mapper;

import com.example.ApiPulse.user.dto.request.CreateUserRequest;
import com.example.ApiPulse.user.dto.request.UpdateUserRequest;
import com.example.ApiPulse.user.dto.response.UserResponse;
import com.example.ApiPulse.user.entity.User;
import org.springframework.stereotype.Component;

@Component
public class UserMapper {

	public User toEntity(CreateUserRequest request) {

		return User.builder()
				.firstName(request.getFirstName())
				.lastName(request.getLastName())
				.email(request.getEmail())
				.active(true)
				.build();
	}

	public UserResponse toResponse(User user) {

		return UserResponse.builder()
				.id(user.getId())
				.firstName(user.getFirstName())
				.lastName(user.getLastName())
				.email(user.getEmail())
				.active(user.getActive())
				.build();
	}

	public void updateEntity(
			User user,
			UpdateUserRequest request) {

		if (request.getFirstName() != null) {
			user.setFirstName(request.getFirstName());
		}

		if (request.getLastName() != null) {
			user.setLastName(request.getLastName());
		}

		if (request.getEmail() != null) {
			user.setEmail(request.getEmail());
		}

		if (request.getActive() != null) {
			user.setActive(request.getActive());
		}
	}
}