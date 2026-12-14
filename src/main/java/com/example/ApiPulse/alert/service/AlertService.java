package com.example.ApiPulse.alert.service;

import com.example.ApiPulse.alert.dto.request.CreateAlertRuleRequest;
import com.example.ApiPulse.alert.dto.request.UpdateAlertRuleRequest;
import com.example.ApiPulse.alert.dto.response.AlertRuleResponse;
import com.example.ApiPulse.alert.entity.AlertEventType;

import java.util.List;

public interface AlertService {

	AlertRuleResponse createAlertRule(CreateAlertRuleRequest request);

	AlertRuleResponse getAlertRuleById(Long alertRuleId);

	AlertRuleResponse getAlertRuleByMonitoring(Long monitoringId);

	List<AlertRuleResponse> getAllAlertRules();

	AlertRuleResponse updateAlertRule(
			Long alertRuleId,
			UpdateAlertRuleRequest request
	);

	void deleteAlertRule(Long alertRuleId);

	void processIncidentEvent(Long incidentId, AlertEventType eventType);
}