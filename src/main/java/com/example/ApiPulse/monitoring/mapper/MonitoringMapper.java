package com.example.ApiPulse.monitoring.mapper;

import com.example.ApiPulse.monitoring.dto.request.CreateMonitoringRequest;
import com.example.ApiPulse.monitoring.dto.request.UpdateMonitoringRequest;
import com.example.ApiPulse.monitoring.dto.response.MonitoringResponse;
import com.example.ApiPulse.monitoring.entity.Monitoring;
import org.springframework.stereotype.Component;

@Component
public class MonitoringMapper {

	public Monitoring toEntity(
			CreateMonitoringRequest request) {

		return Monitoring.builder()
				.intervalMinutes(request.getIntervalMinutes())
				.active(true)
				.build();
	}

	public MonitoringResponse toResponse(
			Monitoring monitoring) {

		return MonitoringResponse.builder()
				.id(monitoring.getId())
				.endpointId(
						monitoring.getEndpoint().getId()
				)
				.endpointName(
						monitoring.getEndpoint().getName()
				)
				.intervalMinutes(
						monitoring.getIntervalMinutes()
				)
				.active(
						monitoring.getActive()
				)
				.createdAt(
						monitoring.getCreatedAt()
				)
				.updatedAt(
						monitoring.getUpdatedAt()
				)
				.build();
	}

	public void updateEntity(
			Monitoring monitoring,
			UpdateMonitoringRequest request) {

		if (request.getIntervalMinutes() != null) {
			monitoring.setIntervalMinutes(
					request.getIntervalMinutes()
			);
		}

		if (request.getActive() != null) {
			monitoring.setActive(
					request.getActive()
			);
		}
	}
}