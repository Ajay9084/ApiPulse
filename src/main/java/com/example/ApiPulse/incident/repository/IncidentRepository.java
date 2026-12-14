package com.example.ApiPulse.incident.repository;

import com.example.ApiPulse.incident.entity.Incident;
import com.example.ApiPulse.incident.entity.IncidentStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface IncidentRepository extends JpaRepository<Incident, Long> {

	Optional<Incident> findByMonitoringIdAndStatus(
			Long monitoringId,
			IncidentStatus status
	);

	List<Incident> findByMonitoringIdOrderByStartedAtDesc(
			Long monitoringId
	);

	List<Incident> findAllByOrderByStartedAtDesc(
	);

	boolean existsByMonitoringIdAndStatus(
			Long monitoringId,
			IncidentStatus status
	);
}