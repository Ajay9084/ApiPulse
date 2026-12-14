package com.example.ApiPulse.apiendpoint.controller;

import com.example.ApiPulse.apiendpoint.dto.request.CreateApiEndpointRequest;
import com.example.ApiPulse.apiendpoint.dto.request.UpdateApiEndpointRequest;
import com.example.ApiPulse.apiendpoint.dto.response.ApiEndpointResponse;
import com.example.ApiPulse.apiendpoint.service.ApiEndpointService;
import com.example.ApiPulse.common.response.ApiResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1")
public class ApiEndpointController {

	private final ApiEndpointService apiEndpointService;

	@PostMapping("/projects/{projectId}/endpoints")
	public ResponseEntity<ApiResponse<ApiEndpointResponse>> createEndpoint(
			@PathVariable Long projectId,
			@Valid @RequestBody CreateApiEndpointRequest request) {

		ApiEndpointResponse response =
				apiEndpointService.createEndpoint(
						projectId,
						request
				);

		ApiResponse<ApiEndpointResponse> apiResponse =
				ApiResponse.<ApiEndpointResponse>builder()
						.success(true)
						.status(HttpStatus.CREATED.value())
						.message("API endpoint created successfully")
						.data(response)
						.build();

		return ResponseEntity
				.status(HttpStatus.CREATED)
				.body(apiResponse);
	}

	@GetMapping("/projects/{projectId}/endpoints")
	public ResponseEntity<ApiResponse<List<ApiEndpointResponse>>>
	getEndpointsByProject(
			@PathVariable Long projectId) {

		List<ApiEndpointResponse> response =
				apiEndpointService.getEndpointsByProject(
						projectId
				);

		ApiResponse<List<ApiEndpointResponse>> apiResponse =
				ApiResponse.<List<ApiEndpointResponse>>builder()
						.success(true)
						.status(HttpStatus.OK.value())
						.message("API endpoints fetched successfully")
						.data(response)
						.build();

		return ResponseEntity.ok(apiResponse);
	}

	@GetMapping("/endpoints/{endpointId}")
	public ResponseEntity<ApiResponse<ApiEndpointResponse>>
	getEndpointById(
			@PathVariable Long endpointId) {

		ApiEndpointResponse response =
				apiEndpointService.getEndpointById(
						endpointId
				);

		ApiResponse<ApiEndpointResponse> apiResponse =
				ApiResponse.<ApiEndpointResponse>builder()
						.success(true)
						.status(HttpStatus.OK.value())
						.message("API endpoint fetched successfully")
						.data(response)
						.build();

		return ResponseEntity.ok(apiResponse);
	}

	@PatchMapping("/endpoints/{endpointId}")
	public ResponseEntity<ApiResponse<ApiEndpointResponse>>
	updateEndpoint(
			@PathVariable Long endpointId,
			@Valid @RequestBody UpdateApiEndpointRequest request) {

		ApiEndpointResponse response =
				apiEndpointService.updateEndpoint(
						endpointId,
						request
				);

		ApiResponse<ApiEndpointResponse> apiResponse =
				ApiResponse.<ApiEndpointResponse>builder()
						.success(true)
						.status(HttpStatus.OK.value())
						.message("API endpoint updated successfully")
						.data(response)
						.build();

		return ResponseEntity.ok(apiResponse);
	}

	@DeleteMapping("/endpoints/{endpointId}")
	public ResponseEntity<ApiResponse<Object>>
	deleteEndpoint(
			@PathVariable Long endpointId) {

		apiEndpointService.deleteEndpoint(endpointId);

		ApiResponse<Object> apiResponse =
				ApiResponse.builder()
						.success(true)
						.status(HttpStatus.OK.value())
						.message("API endpoint deleted successfully")
						.data(null)
						.build();

		return ResponseEntity.ok(apiResponse);
	}
}