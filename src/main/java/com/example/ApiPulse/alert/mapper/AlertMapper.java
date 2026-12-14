package com.example.ApiPulse.alert.mapper;

import com.example.ApiPulse.alert.dto.response.AlertRuleResponse;
import com.example.ApiPulse.alert.entity.AlertRule;
import org.springframework.stereotype.Component;

@Component
public class AlertMapper {

	public AlertRuleResponse toResponse(AlertRule alertRule) {
		return AlertRuleResponse.builder()
				.id(alertRule.getId())
				.monitoringId(alertRule.getMonitoring().getId())
				.recipient(alertRule.getRecipient())
				.enabled(alertRule.getEnabled())
				.notifyOnRecovery(alertRule.getNotifyOnRecovery())
				.createdAt(alertRule.getCreatedAt())
				.updatedAt(alertRule.getUpdatedAt())
				.build();
	}
}