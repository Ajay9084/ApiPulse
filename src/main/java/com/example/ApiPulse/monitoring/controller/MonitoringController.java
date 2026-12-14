package com.example.ApiPulse.monitoring.controller;

import com.example.ApiPulse.common.response.ApiResponse;
import com.example.ApiPulse.monitoring.dto.request.CreateMonitoringRequest;
import com.example.ApiPulse.monitoring.dto.request.UpdateMonitoringRequest;
import com.example.ApiPulse.monitoring.dto.response.MonitorExecutionResponse;
import com.example.ApiPulse.monitoring.dto.response.MonitoringResponse;
import com.example.ApiPulse.monitoring.service.MonitoringService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1")
public class MonitoringController {

	private final MonitoringService monitoringService;

	@PostMapping(
			"/endpoints/{endpointId}/monitoring"
	)
	public ResponseEntity<
			ApiResponse<MonitoringResponse>
			> createMonitoring(
			@PathVariable Long endpointId,
			@Valid @RequestBody
			CreateMonitoringRequest request) {

		MonitoringResponse response =
				monitoringService.createMonitoring(
						endpointId,
						request
				);

		ApiResponse<MonitoringResponse> apiResponse =
				ApiResponse.<MonitoringResponse>builder()
						.success(true)
						.status(HttpStatus.CREATED.value())
						.message(
								"Monitoring created successfully"
						)
						.data(response)
						.build();

		return ResponseEntity
				.status(HttpStatus.CREATED)
				.body(apiResponse);
	}

	@GetMapping(
			"/monitoring/{monitoringId}"
	)
	public ResponseEntity<
			ApiResponse<MonitoringResponse>
			> getMonitoringById(
			@PathVariable Long monitoringId) {

		MonitoringResponse response =
				monitoringService.getMonitoringById(
						monitoringId
				);

		ApiResponse<MonitoringResponse> apiResponse =
				ApiResponse.<MonitoringResponse>builder()
						.success(true)
						.status(HttpStatus.OK.value())
						.message(
								"Monitoring fetched successfully"
						)
						.data(response)
						.build();

		return ResponseEntity.ok(apiResponse);
	}

	@GetMapping(
			"/endpoints/{endpointId}/monitoring"
	)
	public ResponseEntity<
			ApiResponse<MonitoringResponse>
			> getMonitoringByEndpoint(
			@PathVariable Long endpointId) {

		MonitoringResponse response =
				monitoringService
						.getMonitoringByEndpoint(
								endpointId
						);

		ApiResponse<MonitoringResponse> apiResponse =
				ApiResponse.<MonitoringResponse>builder()
						.success(true)
						.status(HttpStatus.OK.value())
						.message(
								"Monitoring fetched successfully"
						)
						.data(response)
						.build();

		return ResponseEntity.ok(apiResponse);
	}

	@GetMapping("/monitoring")
	public ResponseEntity<
			ApiResponse<List<MonitoringResponse>>
			> getAllMonitoring() {

		List<MonitoringResponse> response =
				monitoringService.getAllMonitoring();

		ApiResponse<List<MonitoringResponse>> apiResponse =
				ApiResponse.<List<MonitoringResponse>>builder()
						.success(true)
						.status(HttpStatus.OK.value())
						.message(
								"Monitoring records fetched successfully"
						)
						.data(response)
						.build();

		return ResponseEntity.ok(apiResponse);
	}

	@PatchMapping(
			"/monitoring/{monitoringId}"
	)
	public ResponseEntity<
			ApiResponse<MonitoringResponse>
			> updateMonitoring(
			@PathVariable Long monitoringId,
			@Valid @RequestBody
			UpdateMonitoringRequest request) {

		MonitoringResponse response =
				monitoringService.updateMonitoring(
						monitoringId,
						request
				);

		ApiResponse<MonitoringResponse> apiResponse =
				ApiResponse.<MonitoringResponse>builder()
						.success(true)
						.status(HttpStatus.OK.value())
						.message(
								"Monitoring updated successfully"
						)
						.data(response)
						.build();

		return ResponseEntity.ok(apiResponse);
	}

	@DeleteMapping(
			"/monitoring/{monitoringId}"
	)
	public ResponseEntity<ApiResponse<Object>>
	deleteMonitoring(
			@PathVariable Long monitoringId) {

		monitoringService.deleteMonitoring(
				monitoringId
		);

		ApiResponse<Object> apiResponse =
				ApiResponse.builder()
						.success(true)
						.status(HttpStatus.OK.value())
						.message(
								"Monitoring deleted successfully"
						)
						.data(null)
						.build();

		return ResponseEntity.ok(apiResponse);
	}

	@PostMapping(
			"/endpoints/{endpointId}/monitor"
	)
	public ResponseEntity<
			ApiResponse<MonitorExecutionResponse>
			> executeMonitoring(
			@PathVariable Long endpointId) {

		MonitorExecutionResponse response =
				monitoringService.executeMonitoring(
						endpointId
				);

		ApiResponse<MonitorExecutionResponse> apiResponse =
				ApiResponse.<MonitorExecutionResponse>builder()
						.success(true)
						.status(HttpStatus.OK.value())
						.message(
								"API monitored successfully"
						)
						.data(response)
						.build();

		return ResponseEntity.ok(apiResponse);
	}
}