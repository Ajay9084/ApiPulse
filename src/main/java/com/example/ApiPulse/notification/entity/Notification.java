package com.example.ApiPulse.notification.entity;

import com.example.ApiPulse.incident.entity.Incident;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(
		name = "notifications",
		indexes = {
				@Index(name = "idx_notifications_incident", columnList = "incident_id"),
				@Index(name = "idx_notifications_status", columnList = "status"),
				@Index(name = "idx_notifications_created_at", columnList = "created_at")
		}
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Notification {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "incident_id", nullable = false)
	private Incident incident;

	@Enumerated(EnumType.STRING)
	@Column(name = "notification_type", nullable = false, length = 20)
	private NotificationType notificationType;

	@Column(nullable = false, length = 320)
	private String recipient;

	@Column(nullable = false, length = 255)
	private String subject;

	@Column(nullable = false, columnDefinition = "TEXT")
	private String message;

	@Enumerated(EnumType.STRING)
	@Column(nullable = false, length = 20)
	@Builder.Default
	private NotificationStatus status = NotificationStatus.PENDING;

	@Column(name = "created_at", nullable = false, updatable = false)
	private LocalDateTime createdAt;

	@Column(name = "sent_at")
	private LocalDateTime sentAt;

	@Column(name = "error_message", columnDefinition = "TEXT")
	private String errorMessage;

	@PrePersist
	protected void onCreate() {
		if (createdAt == null) {
			createdAt = LocalDateTime.now();
		}

		if (status == null) {
			status = NotificationStatus.PENDING;
		}
	}
}