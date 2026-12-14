package com.example.ApiPulse.monitoringresult.mapper;

import com.example.ApiPulse.monitoring.entity.Monitoring;
import com.example.ApiPulse.monitoring.executor.HttpExecutionResult;
import com.example.ApiPulse.monitoringresult.dto.response.MonitoringResultResponse;
import com.example.ApiPulse.monitoringresult.entity.MonitoringResult;
import org.springframework.stereotype.Component;

@Component
public class MonitoringResultMapper {

	public MonitoringResult toEntity(
			Monitoring monitoring,
			HttpExecutionResult executionResult) {

		return MonitoringResult.builder()
				.monitoring(monitoring)
				.statusCode(executionResult.getStatusCode())
				.responseTime(executionResult.getResponseTime())
				.success(executionResult.getSuccess())
				.errorMessage(executionResult.getErrorMessage())
				.build();
	}

	public MonitoringResultResponse toResponse(
			MonitoringResult result) {

		return MonitoringResultResponse.builder()
				.id(result.getId())
				.monitoringId(
						result.getMonitoring().getId()
				)
				.endpointId(
						result.getMonitoring()
								.getEndpoint()
								.getId()
				)
				.endpointName(
						result.getMonitoring()
								.getEndpoint()
								.getName()
				)
				.statusCode(result.getStatusCode())
				.responseTime(result.getResponseTime())
				.success(result.getSuccess())
				.errorMessage(result.getErrorMessage())
				.checkedAt(result.getCheckedAt())
				.build();
	}
}