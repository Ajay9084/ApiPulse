package com.example.ApiPulse.analytics.controller;

import com.example.ApiPulse.analytics.dto.AnalyticsOverviewDTO;
import com.example.ApiPulse.analytics.dto.ResponseTimeDTO;
import com.example.ApiPulse.analytics.dto.AnalyticsOverviewDTO;
import com.example.ApiPulse.analytics.dto.EndpointPerformanceDTO;
import com.example.ApiPulse.analytics.service.AnalyticsService;

import lombok.RequiredArgsConstructor;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/analytics")
@RequiredArgsConstructor
public class AnalyticsController {

	private final AnalyticsService analyticsService;

	// Monitoring-level overview
	@GetMapping("/monitoring/{monitoringId}/overview")
	public ResponseEntity<AnalyticsOverviewDTO> getOverview(
			@PathVariable Long monitoringId) {

		return ResponseEntity.ok(
				analyticsService.getOverview(monitoringId)
		);
	}

	// Monitoring-level response time
	@GetMapping("/monitoring/{monitoringId}/response-time")
	public ResponseEntity<List<ResponseTimeDTO>> getResponseTimeHistory(
			@PathVariable Long monitoringId) {

		return ResponseEntity.ok(
				analyticsService.getResponseTimeHistory(monitoringId)
		);
	}

	// Project-level overview
	@GetMapping("/projects/{projectId}/overview")
	public ResponseEntity<AnalyticsOverviewDTO> getProjectOverview(
			@PathVariable Long projectId,
			@RequestParam(defaultValue = "24h") String period) {

		return ResponseEntity.ok(
				analyticsService.getProjectOverview(projectId, period)
		);
	}

	// Project-level response time
	@GetMapping("/projects/{projectId}/response-time")
	public ResponseEntity<List<ResponseTimeDTO>> getProjectResponseTime(
			@PathVariable Long projectId,
			@RequestParam(defaultValue = "24h") String period) {

		return ResponseEntity.ok(
				analyticsService.getProjectResponseTimeHistory(
						projectId,
						period
				)
		);
	}

	// Project-level endpoint performance
	@GetMapping("/projects/{projectId}/endpoints")
	public ResponseEntity<List<EndpointPerformanceDTO>> getEndpointPerformance(
			@PathVariable Long projectId,
			@RequestParam(defaultValue = "24h") String period) {

		return ResponseEntity.ok(
				analyticsService.getEndpointPerformance(projectId, period)
		);
	}
}