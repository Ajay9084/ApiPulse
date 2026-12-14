package com.example.ApiPulse.incident.service;

import com.example.ApiPulse.incident.dto.response.IncidentResponse;

import java.util.List;

public interface IncidentService {

	List<IncidentResponse> getAllIncidents();

	IncidentResponse getIncidentById(Long incidentId);

	List<IncidentResponse> getIncidentsByMonitoring(Long monitoringId);

	void deleteResolvedIncident(Long incidentId);

	void handleMonitoringResult(
			Long monitoringId,
			boolean success,
			String errorMessage
	);
}