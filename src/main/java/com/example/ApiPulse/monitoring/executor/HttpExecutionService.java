package com.example.ApiPulse.monitoring.executor;

import com.example.ApiPulse.apiendpoint.entity.ApiEndpoint;

public interface HttpExecutionService {

	HttpExecutionResult execute(
			ApiEndpoint endpoint
	);
}