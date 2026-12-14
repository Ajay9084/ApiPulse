package com.example.ApiPulse.notification.dto.response;

import com.example.ApiPulse.notification.entity.NotificationStatus;
import com.example.ApiPulse.notification.entity.NotificationType;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;

@Getter
@Builder
public class NotificationResponse {

	private Long id;

	private Long incidentId;

	private NotificationType notificationType;

	private String recipient;

	private String subject;

	private String message;

	private NotificationStatus status;

	private LocalDateTime createdAt;

	private LocalDateTime sentAt;

	private String errorMessage;
}