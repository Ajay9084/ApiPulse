package com.example.ApiPulse.alert.entity;

import com.example.ApiPulse.incident.entity.Incident;
import com.example.ApiPulse.notification.entity.Notification;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(
		name = "alert_events",
		uniqueConstraints = {
				@UniqueConstraint(
						name = "uk_alert_event_rule_incident_type",
						columnNames = {
								"alert_rule_id",
								"incident_id",
								"event_type"
						}
				)
		}
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AlertEvent {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "alert_rule_id", nullable = false)
	private AlertRule alertRule;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "incident_id", nullable = false)
	private Incident incident;

	@Enumerated(EnumType.STRING)
	@Column(name = "event_type", nullable = false, length = 30)
	private AlertEventType eventType;

	@OneToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "notification_id", unique = true)
	private Notification notification;

	@Column(name = "created_at", nullable = false, updatable = false)
	private LocalDateTime createdAt;

	@PrePersist
	protected void onCreate() {
		if (createdAt == null) {
			createdAt = LocalDateTime.now();
		}
	}
}