package com.example.ApiPulse.notification.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(
		name = "notification_history",
		indexes = {
				@Index(
						name = "idx_notification_history_notification",
						columnList = "notification_id"
				),
				@Index(
						name = "idx_notification_history_attempted_at",
						columnList = "attempted_at"
				)
		}
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class NotificationHistory {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "notification_id", nullable = false)
	private Notification notification;

	@Column(name = "attempt_number", nullable = false)
	private Integer attemptNumber;

	@Enumerated(EnumType.STRING)
	@Column(nullable = false, length = 20)
	private NotificationStatus status;

	@Column(name = "error_message", columnDefinition = "TEXT")
	private String errorMessage;

	@Column(name = "attempted_at", nullable = false, updatable = false)
	private LocalDateTime attemptedAt;

	@PrePersist
	protected void onCreate() {
		if (attemptedAt == null) {
			attemptedAt = LocalDateTime.now();
		}
	}
}