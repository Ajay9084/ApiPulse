
package com.example.ApiPulse.analytics.dto;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AnalyticsOverviewDTO {

	private Long totalChecks;
	private Long successfulChecks;
	private Long failedChecks;

	private Double uptimePercentage;
	private Double failureRate;

	private Double averageResponseTime;
}
