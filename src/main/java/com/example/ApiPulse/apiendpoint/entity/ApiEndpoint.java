package com.example.ApiPulse.apiendpoint.entity;

import com.example.ApiPulse.common.enums.HttpMethod;
import com.example.ApiPulse.project.entity.Project;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(
		name = "api_endpoints",
		indexes = {
				@Index(
						name = "idx_api_endpoints_project",
						columnList = "project_id"
				)
		}
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ApiEndpoint {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(
			name = "project_id",
			nullable = false
	)
	private Project project;

	@Column(nullable = false, length = 100)
	private String name;

	@Column(nullable = false, length = 500)
	private String url;

	@Enumerated(EnumType.STRING)
	@Column(nullable = false, length = 10)
	private HttpMethod method;

	@Column(columnDefinition = "TEXT")
	private String headers;

	@Column(name = "request_body", columnDefinition = "TEXT")
	private String requestBody;

	@Column(name = "expected_status_code", nullable = false)
	private Integer expectedStatusCode;

	@Column(nullable = false)
	private Integer timeout;

	@Builder.Default
	@Column(name = "is_active", nullable = false)
	private Boolean active = true;

	@Column(nullable = false, updatable = false)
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