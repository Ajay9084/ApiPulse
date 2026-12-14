package com.example.ApiPulse.alert.repository;

import com.example.ApiPulse.alert.entity.AlertRule;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface AlertRepository extends JpaRepository<AlertRule, Long> {

	Optional<AlertRule> findByMonitoringId(Long monitoringId);

	List<AlertRule> findByEnabledTrue();

	boolean existsByMonitoringId(Long monitoringId);
}