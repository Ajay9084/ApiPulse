package com.example.ApiPulse.incident.entity;

import com.example.ApiPulse.monitoring.entity.Monitoring;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(
		name = "incidents",
		indexes = {
				@Index(
						name = "idx_incidents_monitoring",
						columnList = "monitoring_id"
				),
				@Index(
						name = "idx_incidents_status",
						columnList = "status"
				)
		}
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Incident {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "monitoring_id", nullable = false)
	private Monitoring monitoring;

	@Enumerated(EnumType.STRING)
	@Column(nullable = false, length = 20)
	private IncidentStatus status;

	@Column(name = "started_at", nullable = false, updatable = false)
	private LocalDateTime startedAt;

	@Column(name = "resolved_at")
	private LocalDateTime resolvedAt;

	@Column(name = "failure_message", columnDefinition = "TEXT")
	private String failureMessage;

	@Column(name = "created_at", nullable = false, updatable = false)
	private LocalDateTime createdAt;

	@PrePersist
	protected void onCreate() {
		LocalDateTime now = LocalDateTime.now();

		if (startedAt == null) {
			startedAt = now;
		}

		if (createdAt == null) {
			createdAt = now;
		}

		if (status == null) {
			status = IncidentStatus.OPEN;
		}
	}
}