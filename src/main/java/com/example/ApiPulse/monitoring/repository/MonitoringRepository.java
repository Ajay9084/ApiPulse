package com.example.ApiPulse.monitoring.repository;

import com.example.ApiPulse.monitoring.entity.Monitoring;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface MonitoringRepository
		extends JpaRepository<Monitoring, Long> {

	Optional<Monitoring> findByEndpointId(Long endpointId);

	boolean existsByEndpointId(Long endpointId);

	List<Monitoring> findByActiveTrue();
}