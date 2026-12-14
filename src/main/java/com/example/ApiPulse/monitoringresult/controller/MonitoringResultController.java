package com.example.ApiPulse.monitoringresult.controller;

import com.example.ApiPulse.common.response.ApiResponse;
import com.example.ApiPulse.monitoringresult.dto.response.MonitoringResultResponse;
import com.example.ApiPulse.monitoringresult.service.MonitoringResultService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/monitoring-results")
@RequiredArgsConstructor
public class MonitoringResultController {

	private final MonitoringResultService monitoringResultService;

	@GetMapping("/{resultId}")
	public ResponseEntity<ApiResponse<MonitoringResultResponse>>
	getResultById(
			@PathVariable Long resultId) {

		MonitoringResultResponse result =
				monitoringResultService
						.getResultById(resultId);

		return ResponseEntity.ok(
				ApiResponse.<MonitoringResultResponse>builder()
						.success(true)
						.status(HttpStatus.OK.value())
						.message(
								"Monitoring result fetched successfully"
						)
						.data(result)
						.build()
		);
	}

	@GetMapping("/monitoring/{monitoringId}")
	public ResponseEntity<ApiResponse<List<MonitoringResultResponse>>>
	getResultsByMonitoring(
			@PathVariable Long monitoringId) {

		List<MonitoringResultResponse> results =
				monitoringResultService
						.getResultsByMonitoring(monitoringId);

		return ResponseEntity.ok(
				ApiResponse.<List<MonitoringResultResponse>>builder()
						.success(true)
						.status(HttpStatus.OK.value())
						.message(
								"Monitoring results fetched successfully"
						)
						.data(results)
						.build()
		);
	}

	@GetMapping("/monitoring/{monitoringId}/latest")
	public ResponseEntity<ApiResponse<List<MonitoringResultResponse>>>
	getLatestResults(
			@PathVariable Long monitoringId) {

		List<MonitoringResultResponse> results =
				monitoringResultService
						.getLatestResults(monitoringId);

		return ResponseEntity.ok(
				ApiResponse.<List<MonitoringResultResponse>>builder()
						.success(true)
						.status(HttpStatus.OK.value())
						.message(
								"Latest monitoring results fetched successfully"
						)
						.data(results)
						.build()
		);
	}
}