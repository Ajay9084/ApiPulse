package com.example.ApiPulse.monitoring.service;

import com.example.ApiPulse.monitoring.dto.request.CreateMonitoringRequest;
import com.example.ApiPulse.monitoring.dto.request.UpdateMonitoringRequest;
import com.example.ApiPulse.monitoring.dto.response.MonitorExecutionResponse;
import com.example.ApiPulse.monitoring.dto.response.MonitoringResponse;

import java.util.List;

public interface MonitoringService {

	MonitoringResponse createMonitoring(
			Long endpointId,
			CreateMonitoringRequest request
	);

	MonitoringResponse getMonitoringById(
			Long monitoringId
	);

	MonitoringResponse getMonitoringByEndpoint(
			Long endpointId
	);

	List<MonitoringResponse> getAllMonitoring();

	MonitoringResponse updateMonitoring(
			Long monitoringId,
			UpdateMonitoringRequest request
	);

	void deleteMonitoring(
			Long monitoringId
	);

	MonitorExecutionResponse executeMonitoring(
			Long endpointId
	);

	void executeMonitoringScheduled(Long monitoringId);
}