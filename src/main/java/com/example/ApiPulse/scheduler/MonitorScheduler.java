package com.example.ApiPulse.scheduler;

import com.example.ApiPulse.monitoring.entity.Monitoring;
import com.example.ApiPulse.monitoring.repository.MonitoringRepository;
import com.example.ApiPulse.monitoringresult.entity.MonitoringResult;
import com.example.ApiPulse.monitoringresult.repository.MonitoringResultRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;

@Component
@RequiredArgsConstructor
@Slf4j
public class MonitorScheduler {

	private final MonitoringRepository monitoringRepository;

	private final MonitoringResultRepository
			monitoringResultRepository;

	private final HealthCheckExecutor healthCheckExecutor;

	@Scheduled(
			fixedDelayString =
					"${app.scheduler.monitoring-delay:60000}"
	)
	public void scheduleMonitoring() {

		LocalDateTime now =
				LocalDateTime.now();

		List<Monitoring> monitorings =
				monitoringRepository.findByActiveTrue();

		for (Monitoring monitoring : monitorings) {

			try {

				if (isMonitoringDue(
						monitoring,
						now
				)) {

					healthCheckExecutor.execute(
							monitoring.getId()
					);
				}

			} catch (Exception exception) {

				log.error(
						"Error while checking monitoring id: {}",
						monitoring.getId(),
						exception
				);
			}
		}
	}

	private boolean isMonitoringDue(
			Monitoring monitoring,
			LocalDateTime now) {

		MonitoringResult latestResult =
				monitoringResultRepository
						.findTopByMonitoringIdOrderByCheckedAtDesc(
								monitoring.getId()
						)
						.orElse(null);

		/*
		 * No previous execution means
		 * monitoring should run immediately.
		 */
		if (latestResult == null) {
			return true;
		}

		LocalDateTime nextExecutionTime =
				latestResult
						.getCheckedAt()
						.plusMinutes(
								monitoring.getIntervalMinutes()
						);

		return !now.isBefore(
				nextExecutionTime
		);
	}
}