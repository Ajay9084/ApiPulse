package com.example.ApiPulse.monitoring.service.Impl;

import com.example.ApiPulse.apiendpoint.entity.ApiEndpoint;
import com.example.ApiPulse.apiendpoint.repository.ApiEndpointRepository;
import com.example.ApiPulse.common.exception.DuplicateResourceException;
import com.example.ApiPulse.common.exception.ForbiddenException;
import com.example.ApiPulse.common.exception.ResourceNotFoundException;
import com.example.ApiPulse.incident.service.IncidentService;
import com.example.ApiPulse.monitoring.dto.request.CreateMonitoringRequest;
import com.example.ApiPulse.monitoring.dto.request.UpdateMonitoringRequest;
import com.example.ApiPulse.monitoring.dto.response.MonitorExecutionResponse;
import com.example.ApiPulse.monitoring.dto.response.MonitoringResponse;
import com.example.ApiPulse.monitoring.entity.Monitoring;
import com.example.ApiPulse.monitoring.executor.HttpExecutionResult;
import com.example.ApiPulse.monitoring.mapper.MonitoringMapper;
import com.example.ApiPulse.monitoring.repository.MonitoringRepository;
import com.example.ApiPulse.monitoring.service.MonitoringService;
import com.example.ApiPulse.monitoringresult.entity.MonitoringResult;
import com.example.ApiPulse.monitoringresult.mapper.MonitoringResultMapper;
import com.example.ApiPulse.monitoringresult.repository.MonitoringResultRepository;
import com.example.ApiPulse.organization.entity.Organization;
import com.example.ApiPulse.organization.repository.OrganizationRepository;
import com.example.ApiPulse.project.entity.Project;
import com.example.ApiPulse.retry.RetryService;
import com.example.ApiPulse.user.entity.User;
import com.example.ApiPulse.user.entity.UserOrganization;
import com.example.ApiPulse.user.repository.UserOrganizationRepository;
import com.example.ApiPulse.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional
public class MonitoringServiceImpl implements MonitoringService {

	private final MonitoringRepository monitoringRepository;

	private final ApiEndpointRepository apiEndpointRepository;

	private final MonitoringMapper monitoringMapper;

	private final RetryService retryService;

	private final OrganizationRepository organizationRepository;

	private final UserRepository userRepository;

	private final UserOrganizationRepository
			userOrganizationRepository;

	private final MonitoringResultRepository monitoringResultRepository;

	private final MonitoringResultMapper monitoringResultMapper;

	private final IncidentService incidentService;

	@Override
	public MonitoringResponse createMonitoring(
			Long endpointId,
			CreateMonitoringRequest request) {

		ApiEndpoint endpoint =
				getEndpoint(endpointId);

		validateEndpointAccess(endpoint);

		if (monitoringRepository
				.existsByEndpointId(endpointId)) {

			throw new DuplicateResourceException(
					"Monitoring already exists for this endpoint"
			);
		}

		Monitoring monitoring =
				monitoringMapper.toEntity(request);

		monitoring.setEndpoint(endpoint);

		Monitoring savedMonitoring =
				monitoringRepository.save(monitoring);

		return monitoringMapper.toResponse(
				savedMonitoring
		);
	}

	@Override
	@Transactional(readOnly = true)
	public MonitoringResponse getMonitoringById(
			Long monitoringId) {

		Monitoring monitoring =
				getMonitoring(monitoringId);

		validateEndpointAccess(
				monitoring.getEndpoint()
		);

		return monitoringMapper.toResponse(
				monitoring
		);
	}

	@Override
	@Transactional(readOnly = true)
	public MonitoringResponse getMonitoringByEndpoint(
			Long endpointId) {

		ApiEndpoint endpoint =
				getEndpoint(endpointId);

		validateEndpointAccess(endpoint);

		Monitoring monitoring =
				monitoringRepository
						.findByEndpointId(endpointId)
						.orElseThrow(() ->
								new ResourceNotFoundException(
										"Monitoring not found for endpoint id: "
												+ endpointId
								)
						);

		return monitoringMapper.toResponse(
				monitoring
		);
	}

	@Override
	@Transactional(readOnly = true)
	public List<MonitoringResponse> getAllMonitoring() {

		return monitoringRepository.findAll()
				.stream()
				.filter(this::hasEndpointAccess)
				.map(monitoringMapper::toResponse)
				.toList();
	}

	@Override
	public MonitoringResponse updateMonitoring(
			Long monitoringId,
			UpdateMonitoringRequest request) {

		Monitoring monitoring =
				getMonitoring(monitoringId);

		validateEndpointAccess(
				monitoring.getEndpoint()
		);

		monitoringMapper.updateEntity(
				monitoring,
				request
		);

		return monitoringMapper.toResponse(
				monitoring
		);
	}

	@Override
	public void deleteMonitoring(
			Long monitoringId) {

		Monitoring monitoring =
				getMonitoring(monitoringId);

		validateEndpointAccess(
				monitoring.getEndpoint()
		);

		monitoringRepository.delete(
				monitoring
		);
	}

	@Override
	public MonitorExecutionResponse executeMonitoring(
			Long endpointId) {

		ApiEndpoint endpoint =
				getEndpoint(endpointId);

		validateEndpointAccess(endpoint);

		Monitoring monitoring =
				monitoringRepository
						.findByEndpointId(endpointId)
						.orElseThrow(() ->
								new ResourceNotFoundException(
										"Monitoring not found for endpoint id: "
												+ endpointId
								)
						);

		HttpExecutionResult result =
				retryService.executeWithRetry(endpoint);

		MonitoringResult monitoringResult =
				monitoringResultMapper.toEntity(
						monitoring,
						result
				);

		monitoringResultRepository.save(
				monitoringResult
		);

		handleIncidentSafely(monitoring.getId(), result);

		return MonitorExecutionResponse.builder()
				.endpointId(endpointId)
				.statusCode(result.getStatusCode())
				.responseTime(result.getResponseTime())
				.success(result.getSuccess())
				.errorMessage(result.getErrorMessage())
				.build();
	}
	private ApiEndpoint getEndpoint(
			Long endpointId) {

		return apiEndpointRepository
				.findById(endpointId)
				.orElseThrow(() ->
						new ResourceNotFoundException(
								"Endpoint not found with id: "
										+ endpointId
						)
				);
	}

	private Monitoring getMonitoring(
			Long monitoringId) {

		return monitoringRepository
				.findById(monitoringId)
				.orElseThrow(() ->
						new ResourceNotFoundException(
								"Monitoring not found with id: "
										+ monitoringId
						)
				);
	}

	private boolean hasEndpointAccess(
			Monitoring monitoring) {

		try {
			validateEndpointAccess(
					monitoring.getEndpoint()
			);
			return true;
		} catch (ForbiddenException exception) {
			return false;
		}
	}

	private void validateEndpointAccess(
			ApiEndpoint endpoint) {

		Project project =
				endpoint.getProject();

		Organization organization =
				project.getOrganization();

		if (!organizationRepository.existsById(
				organization.getId())) {

			throw new ResourceNotFoundException(
					"Organization not found with id: "
							+ organization.getId()
			);
		}

		Authentication authentication =
				SecurityContextHolder
						.getContext()
						.getAuthentication();

		if (authentication == null
				|| !authentication.isAuthenticated()) {

			throw new ForbiddenException(
					"You do not have access to this organization"
			);
		}

		String email =
				authentication.getName();

		User user =
				userRepository.findByEmail(email)
						.orElseThrow(() ->
								new ResourceNotFoundException(
										"Authenticated user not found"
								)
						);

		UserOrganization membership =
				userOrganizationRepository
						.findByUserIdAndOrganizationId(
								user.getId(),
								organization.getId()
						)
						.orElse(null);

		if (membership == null
				|| !Boolean.TRUE.equals(
				membership.getActive())) {

			throw new ForbiddenException(
					"You do not have access to this organization"
			);
		}
	}

	@Override
	public void executeMonitoringScheduled(Long monitoringId) {

		Monitoring monitoring = monitoringRepository
				.findById(monitoringId)
				.orElseThrow(() -> new ResourceNotFoundException(
						"Monitoring not found with id: " + monitoringId
				));

		if (!Boolean.TRUE.equals(monitoring.getActive())) {
			return;
		}

		ApiEndpoint endpoint = monitoring.getEndpoint();

		HttpExecutionResult result =
				retryService.executeWithRetry(endpoint);

		MonitoringResult monitoringResult =
				monitoringResultMapper.toEntity(monitoring, result);

		monitoringResultRepository.save(monitoringResult);

		handleIncidentSafely(monitoring.getId(), result);
	}

	private void handleIncidentSafely(
			Long monitoringId,
			HttpExecutionResult result) {

		try {
			incidentService.handleMonitoringResult(
					monitoringId,
					Boolean.TRUE.equals(result.getSuccess()),
					result.getErrorMessage()
			);
		} catch (RuntimeException exception) {
			log.error(
					"Failed to update incident for monitoring id: {}",
					monitoringId,
					exception
			);
		}
	}
}