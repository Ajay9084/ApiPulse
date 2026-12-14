package com.example.ApiPulse.monitoringresult.service;

import com.example.ApiPulse.monitoringresult.dto.response.MonitoringResultResponse;

import java.util.List;

public interface MonitoringResultService {

	MonitoringResultResponse getResultById(Long resultId);

	List<MonitoringResultResponse> getResultsByMonitoring(
			Long monitoringId
	);

	List<MonitoringResultResponse> getLatestResults(
			Long monitoringId
	);
}