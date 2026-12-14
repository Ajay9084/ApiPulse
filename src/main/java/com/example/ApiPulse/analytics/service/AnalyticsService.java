
package com.example.ApiPulse.analytics.service;

import com.example.ApiPulse.analytics.dto.AnalyticsOverviewDTO;
import com.example.ApiPulse.analytics.dto.EndpointPerformanceDTO;
import com.example.ApiPulse.analytics.dto.ResponseTimeDTO;

import java.util.List;

public interface AnalyticsService {

	AnalyticsOverviewDTO getOverview(Long monitoringId);

	List<ResponseTimeDTO> getResponseTimeHistory(Long monitoringId);

	AnalyticsOverviewDTO getProjectOverview(
			Long projectId,
			String period
	);

	List<ResponseTimeDTO> getProjectResponseTimeHistory(
			Long projectId,
			String period
	);

	List<EndpointPerformanceDTO> getEndpointPerformance(
			Long projectId,
			String period
	);
}
