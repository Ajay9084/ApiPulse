package com.example.ApiPulse.incident.mapper;

import com.example.ApiPulse.incident.dto.response.IncidentResponse;
import com.example.ApiPulse.incident.entity.Incident;
import org.springframework.stereotype.Component;

@Component
public class IncidentMapper {

	public IncidentResponse toResponse(Incident incident) {
		return IncidentResponse.builder()
				.id(incident.getId())
				.monitoringId(incident.getMonitoring().getId())
				.endpointId(
						incident.getMonitoring().getEndpoint().getId()
				)
				.endpointName(
						incident.getMonitoring().getEndpoint().getName()
				)
				.status(incident.getStatus())
				.failureMessage(incident.getFailureMessage())
				.startedAt(incident.getStartedAt())
				.resolvedAt(incident.getResolvedAt())
				.createdAt(incident.getCreatedAt())
				.build();
	}
}