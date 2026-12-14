package com.example.ApiPulse.notification.controller;

import com.example.ApiPulse.common.response.ApiResponse;
import com.example.ApiPulse.incident.service.IncidentService;
import com.example.ApiPulse.notification.dto.response.NotificationResponse;
import com.example.ApiPulse.notification.service.Impl.EmailNotificationServiceImpl;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/notifications")
@RequiredArgsConstructor
public class NotificationController {

	private final EmailNotificationServiceImpl emailNotificationService;
	private final IncidentService incidentService;

	@GetMapping("/{notificationId}")
	public ResponseEntity<ApiResponse<NotificationResponse>> getNotificationById(
			@PathVariable Long notificationId) {

		NotificationResponse notification =
				emailNotificationService.getNotificationById(notificationId);

		// Validate that the current user can access this incident.
		incidentService.getIncidentById(notification.getIncidentId());

		ApiResponse<NotificationResponse> response =
				ApiResponse.<NotificationResponse>builder()
						.success(true)
						.status(HttpStatus.OK.value())
						.message("Notification retrieved successfully")
						.data(notification)
						.build();

		return ResponseEntity.ok(response);
	}

	@GetMapping("/incident/{incidentId}")
	public ResponseEntity<ApiResponse<List<NotificationResponse>>>
	getNotificationsByIncident(@PathVariable Long incidentId) {

		// Validate access even when the incident has no notifications.
		incidentService.getIncidentById(incidentId);

		List<NotificationResponse> notifications =
				emailNotificationService.getNotificationsByIncident(incidentId);

		ApiResponse<List<NotificationResponse>> response =
				ApiResponse.<List<NotificationResponse>>builder()
						.success(true)
						.status(HttpStatus.OK.value())
						.message("Notifications retrieved successfully")
						.data(notifications)
						.build();

		return ResponseEntity.ok(response);
	}
}