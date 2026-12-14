
package com.example.ApiPulse.alert.service.Impl;

import com.example.ApiPulse.alert.dto.request.CreateAlertRuleRequest;
import com.example.ApiPulse.alert.dto.request.UpdateAlertRuleRequest;
import com.example.ApiPulse.alert.dto.response.AlertRuleResponse;
import com.example.ApiPulse.alert.entity.AlertEvent;
import com.example.ApiPulse.alert.entity.AlertEventType;
import com.example.ApiPulse.alert.entity.AlertRule;
import com.example.ApiPulse.alert.mapper.AlertMapper;
import com.example.ApiPulse.alert.repository.AlertEventRepository;
import com.example.ApiPulse.alert.repository.AlertRepository;
import com.example.ApiPulse.alert.service.AlertService;
import com.example.ApiPulse.common.exception.DuplicateResourceException;
import com.example.ApiPulse.common.exception.ResourceNotFoundException;
import com.example.ApiPulse.incident.entity.Incident;
import com.example.ApiPulse.incident.repository.IncidentRepository;
import com.example.ApiPulse.monitoring.entity.Monitoring;
import com.example.ApiPulse.monitoring.repository.MonitoringRepository;
import com.example.ApiPulse.monitoring.service.MonitoringService;
import com.example.ApiPulse.notification.dto.response.NotificationResponse;
import com.example.ApiPulse.notification.entity.Notification;
import com.example.ApiPulse.notification.repository.NotificationRepository;
import com.example.ApiPulse.notification.service.EmailNotificationService;

import lombok.extern.slf4j.Slf4j;

import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Slf4j
public class AlertServiceImpl implements AlertService {

	private final AlertRepository alertRepository;
	private final AlertEventRepository alertEventRepository;
	private final MonitoringRepository monitoringRepository;
	private final IncidentRepository incidentRepository;
	private final NotificationRepository notificationRepository;
	private final MonitoringService monitoringService;
	private final EmailNotificationService emailNotificationService;
	private final AlertMapper alertMapper;

	public AlertServiceImpl(
			AlertRepository alertRepository,
			AlertEventRepository alertEventRepository,
			MonitoringRepository monitoringRepository,
			IncidentRepository incidentRepository,
			NotificationRepository notificationRepository,
			@Lazy MonitoringService monitoringService,
			EmailNotificationService emailNotificationService,
			AlertMapper alertMapper) {

		this.alertRepository = alertRepository;
		this.alertEventRepository = alertEventRepository;
		this.monitoringRepository = monitoringRepository;
		this.incidentRepository = incidentRepository;
		this.notificationRepository = notificationRepository;
		this.monitoringService = monitoringService;
		this.emailNotificationService = emailNotificationService;
		this.alertMapper = alertMapper;
	}

	@Override
	@Transactional
	public AlertRuleResponse createAlertRule(CreateAlertRuleRequest request) {

		monitoringService.getMonitoringById(request.getMonitoringId());

		Monitoring monitoring = monitoringRepository.findById(request.getMonitoringId())
				.orElseThrow(() -> new ResourceNotFoundException(
						"Monitoring not found with id: " + request.getMonitoringId()
				));

		if (alertRepository.existsByMonitoringId(monitoring.getId())) {
			throw new DuplicateResourceException(
					"An alert rule already exists for this monitoring"
			);
		}

		AlertRule alertRule = AlertRule.builder()
				.monitoring(monitoring)
				.recipient(request.getRecipient())
				.enabled(request.getEnabled() == null || request.getEnabled())
				.notifyOnRecovery(
						request.getNotifyOnRecovery() == null
								|| request.getNotifyOnRecovery()
				)
				.build();

		return alertMapper.toResponse(alertRepository.save(alertRule));
	}

	@Override
	@Transactional(readOnly = true)
	public AlertRuleResponse getAlertRuleById(Long alertRuleId) {

		AlertRule alertRule = getRule(alertRuleId);

		monitoringService.getMonitoringById(
				alertRule.getMonitoring().getId()
		);

		return alertMapper.toResponse(alertRule);
	}

	@Override
	@Transactional(readOnly = true)
	public AlertRuleResponse getAlertRuleByMonitoring(Long monitoringId) {

		monitoringService.getMonitoringById(monitoringId);

		AlertRule alertRule = alertRepository.findByMonitoringId(monitoringId)
				.orElseThrow(() -> new ResourceNotFoundException(
						"Alert rule not found for monitoring id: " + monitoringId
				));

		return alertMapper.toResponse(alertRule);
	}

	@Override
	@Transactional(readOnly = true)
	public List<AlertRuleResponse> getAllAlertRules() {

		return alertRepository.findAll()
				.stream()
				.filter(rule -> {
					try {
						monitoringService.getMonitoringById(
								rule.getMonitoring().getId()
						);
						return true;
					} catch (RuntimeException exception) {
						return false;
					}
				})
				.map(alertMapper::toResponse)
				.toList();
	}

	@Override
	@Transactional
	public AlertRuleResponse updateAlertRule(
			Long alertRuleId,
			UpdateAlertRuleRequest request) {

		AlertRule alertRule = getRule(alertRuleId);

		monitoringService.getMonitoringById(
				alertRule.getMonitoring().getId()
		);

		if (request.getRecipient() != null) {
			alertRule.setRecipient(request.getRecipient());
		}

		if (request.getEnabled() != null) {
			alertRule.setEnabled(request.getEnabled());
		}

		if (request.getNotifyOnRecovery() != null) {
			alertRule.setNotifyOnRecovery(request.getNotifyOnRecovery());
		}

		return alertMapper.toResponse(alertRepository.save(alertRule));
	}

	@Override
	@Transactional
	public void deleteAlertRule(Long alertRuleId) {

		AlertRule alertRule = getRule(alertRuleId);

		monitoringService.getMonitoringById(
				alertRule.getMonitoring().getId()
		);

		alertRepository.delete(alertRule);
	}

	@Override
	@Transactional
	public void processIncidentEvent(
			Long incidentId,
			AlertEventType eventType) {

		Incident incident = incidentRepository.findById(incidentId)
				.orElseThrow(() -> new ResourceNotFoundException(
						"Incident not found with id: " + incidentId
				));

		Long monitoringId = incident.getMonitoring().getId();

		AlertRule alertRule = alertRepository.findByMonitoringId(monitoringId)
				.orElse(null);

		if (alertRule == null || !Boolean.TRUE.equals(alertRule.getEnabled())) {
			return;
		}

		if (eventType == AlertEventType.INCIDENT_RESOLVED
				&& !Boolean.TRUE.equals(alertRule.getNotifyOnRecovery())) {
			return;
		}

		if (alertEventRepository.existsByAlertRuleIdAndIncidentIdAndEventType(
				alertRule.getId(),
				incidentId,
				eventType)) {

			log.info(
					"Alert event already processed for incident {} and type {}",
					incidentId,
					eventType
			);
			return;
		}

		AlertEvent alertEvent = AlertEvent.builder()
				.alertRule(alertRule)
				.incident(incident)
				.eventType(eventType)
				.build();

		alertEvent = alertEventRepository.saveAndFlush(alertEvent);

		String subject;
		String message;

		if (eventType == AlertEventType.INCIDENT_OPENED) {

			subject = "ApiPulse Alert: API Incident Detected";

			message = """
                    An API monitoring incident has been detected.

                    Incident ID: %d
                    Monitoring ID: %d
                    Status: OPEN
                    Failure: %s
                    """.formatted(
					incident.getId(),
					monitoringId,
					incident.getFailureMessage()
			);

		} else if (eventType == AlertEventType.INCIDENT_RESOLVED) {

			subject = "ApiPulse Recovery: API Back Online";

			message = """
                    Your monitored API has recovered.

                    Incident ID: %d
                    Monitoring ID: %d
                    Status: RESOLVED
                    Resolved At: %s
                    """.formatted(
					incident.getId(),
					monitoringId,
					incident.getResolvedAt()
			);

		} else {
			throw new IllegalArgumentException(
					"Unsupported alert event type: " + eventType
			);
		}

		NotificationResponse response;

		if (eventType == AlertEventType.INCIDENT_OPENED) {
			response = emailNotificationService.sendIncidentNotification(
					incidentId,
					alertRule.getRecipient(),
					subject,
					message
			);
		} else {
			response = emailNotificationService.sendRecoveryNotification(
					incidentId,
					alertRule.getRecipient(),
					subject,
					message
			);
		}

		Notification notification = notificationRepository.findById(response.getId())
				.orElseThrow(() -> new ResourceNotFoundException(
						"Notification not found with id: " + response.getId()
				));

		alertEvent.setNotification(notification);
		alertEventRepository.save(alertEvent);
	}

	private AlertRule getRule(Long alertRuleId) {

		return alertRepository.findById(alertRuleId)
				.orElseThrow(() -> new ResourceNotFoundException(
						"Alert rule not found with id: " + alertRuleId
				));
	}
}
