package com.example.ApiPulse.analytics.service.Impl;

import com.example.ApiPulse.analytics.dto.AnalyticsOverviewDTO;
import com.example.ApiPulse.analytics.dto.ResponseTimeDTO;
import com.example.ApiPulse.analytics.dto.EndpointPerformanceDTO;
import com.example.ApiPulse.analytics.service.AnalyticsService;

import com.example.ApiPulse.common.exception.ForbiddenException;
import com.example.ApiPulse.common.exception.ResourceNotFoundException;

import com.example.ApiPulse.monitoringresult.entity.MonitoringResult;
import com.example.ApiPulse.monitoringresult.repository.MonitoringResultRepository;

import com.example.ApiPulse.project.entity.Project;
import com.example.ApiPulse.project.repository.ProjectRepository;

import com.example.ApiPulse.user.entity.User;
import com.example.ApiPulse.user.entity.UserOrganization;
import com.example.ApiPulse.user.repository.UserRepository;
import com.example.ApiPulse.user.repository.UserOrganizationRepository;

import lombok.RequiredArgsConstructor;

import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class AnalyticsServiceImpl implements AnalyticsService {

	private final MonitoringResultRepository monitoringResultRepository;
	private final ProjectRepository projectRepository;
	private final UserRepository userRepository;
	private final UserOrganizationRepository userOrganizationRepository;

	// Existing monitoring-level overview
	@Override
	public AnalyticsOverviewDTO getOverview(Long monitoringId) {

		List<MonitoringResult> results =
				monitoringResultRepository
						.findByMonitoringIdOrderByCheckedAtDesc(monitoringId);

		long totalChecks = results.size();

		long successfulChecks = results.stream()
				.filter(result -> Boolean.TRUE.equals(result.getSuccess()))
				.count();

		long failedChecks = totalChecks - successfulChecks;

		double uptimePercentage = totalChecks == 0
				? 0.0
				: (successfulChecks * 100.0) / totalChecks;

		double failureRate = totalChecks == 0
				? 0.0
				: (failedChecks * 100.0) / totalChecks;

		double averageResponseTime = results.stream()
				.filter(result -> result.getResponseTime() != null)
				.mapToLong(MonitoringResult::getResponseTime)
				.average()
				.orElse(0.0);

		return AnalyticsOverviewDTO.builder()
				.totalChecks(totalChecks)
				.successfulChecks(successfulChecks)
				.failedChecks(failedChecks)
				.uptimePercentage(round(uptimePercentage))
				.failureRate(round(failureRate))
				.averageResponseTime(round(averageResponseTime))
				.build();
	}

	// Existing monitoring-level response-time history
	@Override
	public List<ResponseTimeDTO> getResponseTimeHistory(Long monitoringId) {

		return monitoringResultRepository
				.findTop10ByMonitoringIdOrderByCheckedAtDesc(monitoringId)
				.stream()
				.filter(result -> result.getResponseTime() != null)
				.map(result -> ResponseTimeDTO.builder()
						.checkedAt(result.getCheckedAt())
						.responseTime(result.getResponseTime())
						.build())
				.toList();
	}

	// Project-level overview
	@Override
	public AnalyticsOverviewDTO getProjectOverview(
			Long projectId,
			String period
	) {

		validateProjectAccess(projectId);

		DateRange dateRange = getDateRange(period);

		MonitoringResultRepository.ProjectOverviewProjection result =
				monitoringResultRepository.getProjectOverview(
						projectId,
						dateRange.startTime(),
						dateRange.endTime()
				);

		long totalChecks = safeLong(result.getTotalChecks());
		long successfulChecks = safeLong(result.getSuccessfulChecks());
		long failedChecks = safeLong(result.getFailedChecks());

		double uptimePercentage = totalChecks == 0
				? 0.0
				: (successfulChecks * 100.0) / totalChecks;

		double failureRate = totalChecks == 0
				? 0.0
				: (failedChecks * 100.0) / totalChecks;

		double averageResponseTime = result.getAverageResponseTime() == null
				? 0.0
				: result.getAverageResponseTime();

		return AnalyticsOverviewDTO.builder()
				.totalChecks(totalChecks)
				.successfulChecks(successfulChecks)
				.failedChecks(failedChecks)
				.uptimePercentage(round(uptimePercentage))
				.failureRate(round(failureRate))
				.averageResponseTime(round(averageResponseTime))
				.build();
	}

	// Project-level response-time history
	@Override
	public List<ResponseTimeDTO> getProjectResponseTimeHistory(
			Long projectId,
			String period
	) {

		validateProjectAccess(projectId);

		DateRange dateRange = getDateRange(period);

		return monitoringResultRepository.getProjectResponseTime(
						projectId,
						dateRange.startTime(),
						dateRange.endTime(),
						PageRequest.of(0, 1000)
				)
				.stream()
				.map(result -> ResponseTimeDTO.builder()
						.checkedAt(result.getCheckedAt())
						.responseTime(result.getResponseTime())
						.build())
				.toList();
	}

	// Endpoint-level performance comparison
	@Override
	public List<EndpointPerformanceDTO> getEndpointPerformance(
			Long projectId,
			String period
	) {

		validateProjectAccess(projectId);

		DateRange dateRange = getDateRange(period);

		return monitoringResultRepository.getEndpointPerformance(
						projectId,
						dateRange.startTime(),
						dateRange.endTime()
				)
				.stream()
				.map(result -> {

					long totalChecks = safeLong(result.getTotalChecks());
					long successfulChecks = safeLong(result.getSuccessfulChecks());
					long failedChecks = safeLong(result.getFailedChecks());

					double uptimePercentage = totalChecks == 0
							? 0.0
							: (successfulChecks * 100.0) / totalChecks;

					double averageResponseTime =
							result.getAverageResponseTime() == null
									? 0.0
									: result.getAverageResponseTime();

					return EndpointPerformanceDTO.builder()
							.endpointId(result.getEndpointId())
							.endpointName(result.getEndpointName())
							.url(result.getUrl())
							.method(result.getMethod() == null
									? null
									: result.getMethod().name())
							.totalChecks(totalChecks)
							.successfulChecks(successfulChecks)
							.failedChecks(failedChecks)
							.uptimePercentage(round(uptimePercentage))
							.averageResponseTime(round(averageResponseTime))
							.build();
				})
				.toList();
	}

	// Verify project and active organization membership
	private void validateProjectAccess(Long projectId) {

		Project project = projectRepository.findById(projectId)
				.orElseThrow(() -> new ResourceNotFoundException(
						"Project not found with id: " + projectId
				));

		Authentication authentication =
				SecurityContextHolder.getContext().getAuthentication();

		if (authentication == null
				|| !authentication.isAuthenticated()
				|| authentication instanceof AnonymousAuthenticationToken) {
			throw new ForbiddenException("User is not authenticated");
		}

		String email = authentication.getName();

		User user = userRepository.findByEmail(email)
				.orElseThrow(() -> new ResourceNotFoundException(
						"Authenticated user not found"
				));

		Long organizationId = project.getOrganization().getId();

		UserOrganization membership =
				userOrganizationRepository
						.findByUserIdAndOrganizationId(
								user.getId(),
								organizationId
						)
						.orElse(null);

		if (membership == null
				|| !Boolean.TRUE.equals(membership.getActive())) {
			throw new ForbiddenException(
					"You do not have access to this project"
			);
		}
	}

	// Supported periods: 24h, 7d, 30d
	private DateRange getDateRange(String period) {

		if (period == null) {
			throw new ResponseStatusException(
					HttpStatus.BAD_REQUEST,
					"Period is required. Allowed values: 24h, 7d, 30d"
			);
		}

		LocalDateTime endTime = LocalDateTime.now();

		LocalDateTime startTime = switch (period.toLowerCase()) {
			case "24h" -> endTime.minusHours(24);
			case "7d" -> endTime.minusDays(7);
			case "30d" -> endTime.minusDays(30);
			default -> throw new ResponseStatusException(
					HttpStatus.BAD_REQUEST,
					"Invalid period. Allowed values: 24h, 7d, 30d"
			);
		};

		return new DateRange(startTime, endTime);
	}

	private long safeLong(Long value) {
		return value == null ? 0L : value;
	}

	private double round(double value) {
		return Math.round(value * 100.0) / 100.0;
	}

	private record DateRange(
			LocalDateTime startTime,
			LocalDateTime endTime
	) {
	}
}