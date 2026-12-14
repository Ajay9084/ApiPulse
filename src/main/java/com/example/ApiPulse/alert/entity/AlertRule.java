package com.example.ApiPulse.alert.entity;

import com.example.ApiPulse.monitoring.entity.Monitoring;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(
		name = "alert_rules",
		uniqueConstraints = {
				@UniqueConstraint(
						name = "uk_alert_rules_monitoring",
						columnNames = "monitoring_id"
				)
		},
		indexes = {
				@Index(name = "idx_alert_rules_monitoring", columnList = "monitoring_id")
		}
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AlertRule {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@OneToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "monitoring_id", nullable = false, unique = true)
	private Monitoring monitoring;

	@Column(nullable = false, length = 320)
	private String recipient;

	@Column(nullable = false)
	@Builder.Default
	private Boolean enabled = true;

	@Column(name = "notify_on_recovery", nullable = false)
	@Builder.Default
	private Boolean notifyOnRecovery = true;

	@Column(name = "created_at", nullable = false, updatable = false)
	private LocalDateTime createdAt;

	@Column(name = "updated_at", nullable = false)
	private LocalDateTime updatedAt;

	@PrePersist
	protected void onCreate() {
		LocalDateTime now = LocalDateTime.now();
		createdAt = now;
		updatedAt = now;

		if (enabled == null) enabled = true;
		if (notifyOnRecovery == null) notifyOnRecovery = true;
	}

	@PreUpdate
	protected void onUpdate() {
		updatedAt = LocalDateTime.now();
	}
}