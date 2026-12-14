package com.example.ApiPulse.alert.controller;

import com.example.ApiPulse.alert.dto.request.CreateAlertRuleRequest;
import com.example.ApiPulse.alert.dto.request.UpdateAlertRuleRequest;
import com.example.ApiPulse.alert.dto.response.AlertRuleResponse;
import com.example.ApiPulse.alert.service.AlertService;
import com.example.ApiPulse.common.response.ApiResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/alerts")
@RequiredArgsConstructor
public class AlertController {

	private final AlertService alertService;

	@PostMapping
	public ResponseEntity<ApiResponse<AlertRuleResponse>> createAlertRule(
			@Valid @RequestBody CreateAlertRuleRequest request) {

		AlertRuleResponse alert = alertService.createAlertRule(request);

		return ResponseEntity.status(HttpStatus.CREATED)
				.body(ApiResponse.<AlertRuleResponse>builder()
						.success(true)
						.status(HttpStatus.CREATED.value())
						.message("Alert rule created successfully")
						.data(alert)
						.build());
	}

	@GetMapping
	public ResponseEntity<ApiResponse<List<AlertRuleResponse>>> getAllAlertRules() {

		List<AlertRuleResponse> alerts = alertService.getAllAlertRules();

		return ResponseEntity.ok(
				ApiResponse.<List<AlertRuleResponse>>builder()
						.success(true)
						.status(HttpStatus.OK.value())
						.message("Alert rules retrieved successfully")
						.data(alerts)
						.build()
		);
	}

	@GetMapping("/{alertRuleId}")
	public ResponseEntity<ApiResponse<AlertRuleResponse>> getAlertRuleById(
			@PathVariable Long alertRuleId) {

		AlertRuleResponse alert =
				alertService.getAlertRuleById(alertRuleId);

		return ResponseEntity.ok(
				ApiResponse.<AlertRuleResponse>builder()
						.success(true)
						.status(HttpStatus.OK.value())
						.message("Alert rule retrieved successfully")
						.data(alert)
						.build()
		);
	}

	@GetMapping("/monitoring/{monitoringId}")
	public ResponseEntity<ApiResponse<AlertRuleResponse>> getAlertRuleByMonitoring(
			@PathVariable Long monitoringId) {

		AlertRuleResponse alert =
				alertService.getAlertRuleByMonitoring(monitoringId);

		return ResponseEntity.ok(
				ApiResponse.<AlertRuleResponse>builder()
						.success(true)
						.status(HttpStatus.OK.value())
						.message("Alert rule retrieved successfully")
						.data(alert)
						.build()
		);
	}

	@PatchMapping("/{alertRuleId}")
	public ResponseEntity<ApiResponse<AlertRuleResponse>> updateAlertRule(
			@PathVariable Long alertRuleId,
			@Valid @RequestBody UpdateAlertRuleRequest request) {

		AlertRuleResponse alert =
				alertService.updateAlertRule(alertRuleId, request);

		return ResponseEntity.ok(
				ApiResponse.<AlertRuleResponse>builder()
						.success(true)
						.status(HttpStatus.OK.value())
						.message("Alert rule updated successfully")
						.data(alert)
						.build()
		);
	}

	@DeleteMapping("/{alertRuleId}")
	public ResponseEntity<ApiResponse<Void>> deleteAlertRule(
			@PathVariable Long alertRuleId) {

		alertService.deleteAlertRule(alertRuleId);

		return ResponseEntity.ok(
				ApiResponse.<Void>builder()
						.success(true)
						.status(HttpStatus.OK.value())
						.message("Alert rule deleted successfully")
						.data(null)
						.build()
		);
	}
}