package com.example.ApiPulse.notification.service;

import com.example.ApiPulse.notification.dto.response.NotificationResponse;

import java.util.List;

public interface EmailNotificationService {

	NotificationResponse sendIncidentNotification(
			Long incidentId,
			String recipient,
			String subject,
			String message
	);

	NotificationResponse sendRecoveryNotification(
			Long incidentId,
			String recipient,
			String subject,
			String message
	);

	NotificationResponse getNotificationById(Long notificationId);

	List<NotificationResponse> getNotificationsByIncident(Long incidentId);
}