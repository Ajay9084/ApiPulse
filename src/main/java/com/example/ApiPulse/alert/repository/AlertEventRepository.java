package com.example.ApiPulse.alert.repository;

import com.example.ApiPulse.alert.entity.AlertEvent;
import com.example.ApiPulse.alert.entity.AlertEventType;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AlertEventRepository extends JpaRepository<AlertEvent, Long> {

	boolean existsByAlertRuleIdAndIncidentIdAndEventType(
			Long alertRuleId,
			Long incidentId,
			AlertEventType eventType
	);
}