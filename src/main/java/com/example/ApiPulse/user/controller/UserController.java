package com.example.ApiPulse.user.controller;

import com.example.ApiPulse.common.response.ApiResponse;
import com.example.ApiPulse.user.dto.request.CreateUserRequest;
import com.example.ApiPulse.user.dto.request.UpdateUserRequest;
import com.example.ApiPulse.user.dto.response.MembershipResponse;
import com.example.ApiPulse.user.dto.response.UserResponse;
import com.example.ApiPulse.user.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/users")
@RequiredArgsConstructor
public class UserController {

	private final UserService userService;

	@PostMapping
	public ResponseEntity<ApiResponse<UserResponse>> createUser(
			@Valid @RequestBody CreateUserRequest request) {

		UserResponse response =
				userService.createUser(request);

		return ResponseEntity
				.status(HttpStatus.CREATED)
				.body(
						ApiResponse.<UserResponse>builder()
								.success(true)
								.message("User created successfully")
								.data(response)
								.build()
				);
	}

	@GetMapping("/{id}")
	public ResponseEntity<ApiResponse<UserResponse>> getUserById(
			@PathVariable Long id) {

		UserResponse response =
				userService.getUserById(id);

		return ResponseEntity.ok(
				ApiResponse.<UserResponse>builder()
						.success(true)
						.message("User fetched successfully")
						.data(response)
						.build()
		);
	}

	@GetMapping
	public ResponseEntity<ApiResponse<List<UserResponse>>>
	getAllUsers() {

		List<UserResponse> response =
				userService.getAllUsers();

		return ResponseEntity.ok(
				ApiResponse.<List<UserResponse>>builder()
						.success(true)
						.message("Users fetched successfully")
						.data(response)
						.build()
		);
	}

	@GetMapping("/{userId}/organizations")
	public ResponseEntity<ApiResponse<List<MembershipResponse>>>
	getUserOrganizations(
			@PathVariable Long userId) {

		List<MembershipResponse> response =
				userService.getUserOrganizations(userId);

		return ResponseEntity.ok(
				ApiResponse.<List<MembershipResponse>>builder()
						.success(true)
						.message("User organizations fetched successfully")
						.data(response)
						.build()
		);
	}

	@GetMapping("/organization/{organizationId}")
	public ResponseEntity<ApiResponse<List<UserResponse>>>
	getUsersByOrganization(
			@PathVariable Long organizationId) {

		List<UserResponse> response =
				userService.getUsersByOrganization(
						organizationId
				);

		return ResponseEntity.ok(
				ApiResponse.<List<UserResponse>>builder()
						.success(true)
						.message("Organization users fetched successfully")
						.data(response)
						.build()
		);
	}

	@PatchMapping("/{id}")
	public ResponseEntity<ApiResponse<UserResponse>> updateUser(
			@PathVariable Long id,
			@Valid @RequestBody UpdateUserRequest request) {

		UserResponse response =
				userService.updateUser(id, request);

		return ResponseEntity.ok(
				ApiResponse.<UserResponse>builder()
						.success(true)
						.message("User updated successfully")
						.data(response)
						.build()
		);
	}

	@DeleteMapping("/{id}")
	public ResponseEntity<ApiResponse<Void>> deleteUser(
			@PathVariable Long id) {

		userService.deleteUser(id);

		return ResponseEntity.ok(
				ApiResponse.<Void>builder()
						.success(true)
						.message("User deleted successfully")
						.data(null)
						.build()
		);
	}
}