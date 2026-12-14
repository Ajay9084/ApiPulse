package com.example.ApiPulse.scheduler;

import com.example.ApiPulse.monitoring.service.MonitoringService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class HealthCheckExecutor {

	private final MonitoringService monitoringService;

	public void execute(Long monitoringId) {

		try {

			log.info(
					"Executing scheduled monitoring: {}",
					monitoringId
			);

			monitoringService.executeMonitoringScheduled(
					monitoringId
			);

		} catch (Exception exception) {

			log.error(
					"Scheduled monitoring failed for monitoring id: {}",
					monitoringId,
					exception
			);
		}
	}
}