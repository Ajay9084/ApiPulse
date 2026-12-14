
package com.example.ApiPulse.incident.service.Impl;

import com.example.ApiPulse.alert.entity.AlertEventType;
import com.example.ApiPulse.alert.service.AlertService;
import com.example.ApiPulse.common.exception.BadRequestException;
import com.example.ApiPulse.common.exception.ForbiddenException;
import com.example.ApiPulse.common.exception.ResourceNotFoundException;
import com.example.ApiPulse.incident.dto.response.IncidentResponse;
import com.example.ApiPulse.incident.entity.Incident;
import com.example.ApiPulse.incident.entity.IncidentStatus;
import com.example.ApiPulse.incident.mapper.IncidentMapper;
import com.example.ApiPulse.incident.repository.IncidentRepository;
import com.example.ApiPulse.incident.service.IncidentService;
import com.example.ApiPulse.monitoring.entity.Monitoring;
import com.example.ApiPulse.monitoring.repository.MonitoringRepository;
import com.example.ApiPulse.organization.entity.Organization;
import com.example.ApiPulse.organization.repository.OrganizationRepository;
import com.example.ApiPulse.project.entity.Project;
import com.example.ApiPulse.user.entity.User;
import com.example.ApiPulse.user.entity.UserOrganization;
import com.example.ApiPulse.user.repository.UserOrganizationRepository;
import com.example.ApiPulse.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class IncidentServiceImpl implements IncidentService {

	private final IncidentRepository incidentRepository;
	private final IncidentMapper incidentMapper;
	private final OrganizationRepository organizationRepository;
	private final UserRepository userRepository;
	private final UserOrganizationRepository userOrganizationRepository;
	private final MonitoringRepository monitoringRepository;

	// Alert notification integration
	private final AlertService alertService;

	@Override
	@Transactional(readOnly = true)
	public List<IncidentResponse> getAllIncidents() {
		return incidentRepository.findAllByOrderByStartedAtDesc()
				.stream()
				.filter(this::hasIncidentAccess)
				.map(incidentMapper::toResponse)
				.toList();
	}

	@Override
	@Transactional(readOnly = true)
	public IncidentResponse getIncidentById(Long incidentId) {
		Incident incident = getIncident(incidentId);
		validateIncidentAccess(incident);
		return incidentMapper.toResponse(incident);
	}

	@Override
	@Transactional(readOnly = true)
	public List<IncidentResponse> getIncidentsByMonitoring(Long monitoringId) {
		List<Incident> incidents =
				incidentRepository.findByMonitoringIdOrderByStartedAtDesc(monitoringId);

		// Verify access even when the monitoring has no incidents.
		if (incidents.isEmpty()) {
			throw new ResourceNotFoundException(
					"No incidents found for monitoring id: " + monitoringId
			);
		}

		Monitoring monitoring = incidents.get(0).getMonitoring();
		validateMonitoringAccess(monitoring);

		return incidents.stream()
				.map(incidentMapper::toResponse)
				.toList();
	}

	@Override
	public void deleteResolvedIncident(Long incidentId) {
		Incident incident = getIncident(incidentId);
		validateIncidentAccess(incident);

		if (incident.getStatus() != IncidentStatus.RESOLVED) {
			throw new BadRequestException(
					"Only resolved incidents can be deleted"
			);
		}

		incidentRepository.delete(incident);
	}

	private Incident getIncident(Long incidentId) {
		return incidentRepository.findById(incidentId)
				.orElseThrow(() -> new ResourceNotFoundException(
						"Incident not found with id: " + incidentId
				));
	}

	private boolean hasIncidentAccess(Incident incident) {
		try {
			validateIncidentAccess(incident);
			return true;
		} catch (ForbiddenException exception) {
			return false;
		}
	}

	private void validateIncidentAccess(Incident incident) {
		validateMonitoringAccess(incident.getMonitoring());
	}

	private void validateMonitoringAccess(Monitoring monitoring) {
		Project project = monitoring.getEndpoint().getProject();
		Organization organization = project.getOrganization();

		if (!organizationRepository.existsById(organization.getId())) {
			throw new ResourceNotFoundException(
					"Organization not found with id: " + organization.getId()
			);
		}

		Authentication authentication =
				SecurityContextHolder.getContext().getAuthentication();

		if (authentication == null
				|| !authentication.isAuthenticated()
				|| authentication instanceof AnonymousAuthenticationToken) {

			throw new ForbiddenException(
					"You do not have access to this organization"
			);
		}

		User user = userRepository.findByEmail(authentication.getName())
				.orElseThrow(() -> new ResourceNotFoundException(
						"Authenticated user not found"
				));

		UserOrganization membership =
				userOrganizationRepository
						.findByUserIdAndOrganizationId(
								user.getId(),
								organization.getId()
						)
						.orElse(null);

		if (membership == null ||
				!Boolean.TRUE.equals(membership.getActive())) {
			throw new ForbiddenException(
					"You do not have access to this organization"
			);
		}
	}

	@Override
	@Transactional(propagation = Propagation.REQUIRES_NEW)
	public void handleMonitoringResult(
			Long monitoringId,
			boolean success,
			String errorMessage) {

		Monitoring monitoring = monitoringRepository
				.findById(monitoringId)
				.orElseThrow(() -> new ResourceNotFoundException(
						"Monitoring not found with id: " + monitoringId
				));

		Incident openIncident = incidentRepository
				.findByMonitoringIdAndStatus(
						monitoringId,
						IncidentStatus.OPEN
				)
				.orElse(null);

		// Successful check: resolve the existing incident.
		if (success) {
			if (openIncident != null) {
				openIncident.setStatus(IncidentStatus.RESOLVED);
				openIncident.setResolvedAt(LocalDateTime.now());

				Incident resolvedIncident =
						incidentRepository.saveAndFlush(openIncident);

				// Send recovery notification.
				alertService.processIncidentEvent(
						resolvedIncident.getId(),
						AlertEventType.INCIDENT_RESOLVED
				);
			}

			return;
		}

		// Don't create duplicate open incidents.
		if (openIncident != null) {
			openIncident.setFailureMessage(errorMessage);
			incidentRepository.save(openIncident);
			return;
		}

		// Create a new incident for the final failed result.
		Incident incident = Incident.builder()
				.monitoring(monitoring)
				.status(IncidentStatus.OPEN)
				.startedAt(LocalDateTime.now())
				.failureMessage(
						errorMessage != null && !errorMessage.isBlank()
								? errorMessage
								: "Monitoring check failed"
				)
				.build();

		Incident savedIncident =
				incidentRepository.saveAndFlush(incident);

		// Send failure notification.
		alertService.processIncidentEvent(
				savedIncident.getId(),
				AlertEventType.INCIDENT_OPENED
		);
	}
}
