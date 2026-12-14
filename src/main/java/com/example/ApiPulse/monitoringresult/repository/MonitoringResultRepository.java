
package com.example.ApiPulse.monitoringresult.repository;

import com.example.ApiPulse.common.enums.HttpMethod;
import com.example.ApiPulse.monitoringresult.entity.MonitoringResult;

import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface MonitoringResultRepository
		extends JpaRepository<MonitoringResult, Long> {

	// Monitoring-level analytics

	List<MonitoringResult> findByMonitoringIdOrderByCheckedAtDesc(Long monitoringId);

	List<MonitoringResult> findTop10ByMonitoringIdOrderByCheckedAtDesc(Long monitoringId);

	Optional<MonitoringResult> findTopByMonitoringIdOrderByCheckedAtDesc(Long monitoringId);


	// Project-level overview analytics

	@Query("""
        SELECT
            COUNT(r.id) AS totalChecks,
            COUNT(CASE WHEN r.success = true THEN r.id END) AS successfulChecks,
            COUNT(CASE WHEN r.success = false THEN r.id END) AS failedChecks,
            AVG(r.responseTime) AS averageResponseTime
        FROM MonitoringResult r
        WHERE r.monitoring.endpoint.project.id = :projectId
          AND r.checkedAt >= :startTime
          AND r.checkedAt <= :endTime
    """)
	ProjectOverviewProjection getProjectOverview(
			@Param("projectId") Long projectId,
			@Param("startTime") LocalDateTime startTime,
			@Param("endTime") LocalDateTime endTime
	);


	// Project-level response-time history

	@Query("""
        SELECT
            r.checkedAt AS checkedAt,
            r.responseTime AS responseTime
        FROM MonitoringResult r
        WHERE r.monitoring.endpoint.project.id = :projectId
          AND r.checkedAt >= :startTime
          AND r.checkedAt <= :endTime
          AND r.responseTime IS NOT NULL
        ORDER BY r.checkedAt ASC
    """)
	List<ProjectResponseTimeProjection> getProjectResponseTime(
			@Param("projectId") Long projectId,
			@Param("startTime") LocalDateTime startTime,
			@Param("endTime") LocalDateTime endTime,
			Pageable pageable
	);


	// Project-level endpoint performance

	@Query("""
        SELECT
            e.id AS endpointId,
            e.name AS endpointName,
            e.url AS url,
            e.method AS method,
            COUNT(r.id) AS totalChecks,
            COUNT(CASE WHEN r.success = true THEN r.id END) AS successfulChecks,
            COUNT(CASE WHEN r.success = false THEN r.id END) AS failedChecks,
            AVG(r.responseTime) AS averageResponseTime
        FROM MonitoringResult r
        JOIN r.monitoring m
        JOIN m.endpoint e
        WHERE e.project.id = :projectId
          AND r.checkedAt >= :startTime
          AND r.checkedAt <= :endTime
        GROUP BY e.id, e.name, e.url, e.method
        ORDER BY COUNT(r.id) DESC
    """)
	List<EndpointPerformanceProjection> getEndpointPerformance(
			@Param("projectId") Long projectId,
			@Param("startTime") LocalDateTime startTime,
			@Param("endTime") LocalDateTime endTime
	);


	// Projection interfaces

	interface ProjectOverviewProjection {
		Long getTotalChecks();
		Long getSuccessfulChecks();
		Long getFailedChecks();
		Double getAverageResponseTime();
	}

	interface ProjectResponseTimeProjection {
		LocalDateTime getCheckedAt();
		Long getResponseTime();
	}

	interface EndpointPerformanceProjection {
		Long getEndpointId();
		String getEndpointName();
		String getUrl();
		HttpMethod getMethod();
		Long getTotalChecks();
		Long getSuccessfulChecks();
		Long getFailedChecks();
		Double getAverageResponseTime();
	}
}
