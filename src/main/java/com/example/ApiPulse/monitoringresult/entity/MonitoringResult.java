package com.example.ApiPulse.monitoringresult.entity;

import com.example.ApiPulse.monitoring.entity.Monitoring;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(
		name = "monitoring_results",
		indexes = {
				@Index(
						name = "idx_monitoring_results_monitoring",
						columnList = "monitoring_id"
				),
				@Index(
						name = "idx_monitoring_results_checked_at",
						columnList = "checked_at"
				)
		}
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MonitoringResult {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(
			name = "monitoring_id",
			nullable = false
	)
	private Monitoring monitoring;

	@Column(name = "status_code")
	private Integer statusCode;

	@Column(name = "response_time")
	private Long responseTime;

	@Column(nullable = false)
	private Boolean success;

	@Column(name = "error_message", columnDefinition = "TEXT")
	private String errorMessage;

	@Column(name = "checked_at", nullable = false)
	private LocalDateTime checkedAt;

	@PrePersist
	protected void onCreate() {
		checkedAt = LocalDateTime.now();
	}
}