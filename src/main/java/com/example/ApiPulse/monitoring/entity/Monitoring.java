package com.example.ApiPulse.monitoring.entity;

import com.example.ApiPulse.apiendpoint.entity.ApiEndpoint;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(
		name = "monitorings",
		indexes = {
				@Index(
						name = "idx_monitorings_endpoint",
						columnList = "endpoint_id"
				)
		},
		uniqueConstraints = {
				@UniqueConstraint(
						name = "uk_monitorings_endpoint",
						columnNames = "endpoint_id"
				)
		}
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Monitoring {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@OneToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(
			name = "endpoint_id",
			nullable = false,
			unique = true
	)
	private ApiEndpoint endpoint;

	@Column(
			name = "interval_minutes",
			nullable = false
	)
	private Integer intervalMinutes;

	@Builder.Default
	@Column(
			name = "is_active",
			nullable = false
	)
	private Boolean active = true;

	@Column(
			nullable = false,
			updatable = false
	)
	private LocalDateTime createdAt;

	private LocalDateTime updatedAt;

	@PrePersist
	protected void onCreate() {
		createdAt = LocalDateTime.now();
		updatedAt = LocalDateTime.now();
	}

	@PreUpdate
	protected void onUpdate() {
		updatedAt = LocalDateTime.now();
	}
}