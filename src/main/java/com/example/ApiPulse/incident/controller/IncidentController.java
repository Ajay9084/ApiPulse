package com.example.ApiPulse.incident.controller;


import com.example.ApiPulse.common.response.ApiResponse;
import com.example.ApiPulse.incident.dto.response.IncidentResponse;
import com.example.ApiPulse.incident.service.IncidentService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/incidents")
@RequiredArgsConstructor
public class IncidentController {

	private final IncidentService incidentService;

	@GetMapping
	public ResponseEntity<ApiResponse<List<IncidentResponse>>> getAllIncidents() {
		return ResponseEntity.ok(
				ApiResponse.<List<IncidentResponse>>builder()
						.success(true)
						.status(HttpStatus.OK.value())
						.message("Incidents fetched successfully")
						.data(incidentService.getAllIncidents())
						.build()
		);
	}

	@GetMapping("/{incidentId}")
	public ResponseEntity<ApiResponse<IncidentResponse>> getIncidentById(
			@PathVariable Long incidentId) {

		return ResponseEntity.ok(
				ApiResponse.<IncidentResponse>builder()
						.success(true)
						.status(HttpStatus.OK.value())
						.message("Incident fetched successfully")
						.data(incidentService.getIncidentById(incidentId))
						.build()
		);
	}

	@GetMapping("/monitoring/{monitoringId}")
	public ResponseEntity<ApiResponse<List<IncidentResponse>>> getIncidentsByMonitoring(
			@PathVariable Long monitoringId) {

		return ResponseEntity.ok(
				ApiResponse.<List<IncidentResponse>>builder()
						.success(true)
						.status(HttpStatus.OK.value())
						.message("Monitoring incidents fetched successfully")
						.data(incidentService.getIncidentsByMonitoring(monitoringId))
						.build()
		);
	}

	@DeleteMapping("/{incidentId}")
	public ResponseEntity<ApiResponse<Void>> deleteResolvedIncident(
			@PathVariable Long incidentId) {

		incidentService.deleteResolvedIncident(incidentId);

		return ResponseEntity.ok(
				ApiResponse.<Void>builder()
						.success(true)
						.status(HttpStatus.OK.value())
						.message("Resolved incident deleted successfully")
						.data(null)
						.build()
		);
	}
}