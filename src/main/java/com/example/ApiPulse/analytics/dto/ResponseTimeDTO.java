
package com.example.ApiPulse.analytics.dto;

import lombok.*;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ResponseTimeDTO {

	private LocalDateTime checkedAt;
	private Long responseTime;
}
