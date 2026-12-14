package com.example.ApiPulse.retry;

import com.example.ApiPulse.apiendpoint.entity.ApiEndpoint;
import com.example.ApiPulse.monitoring.executor.HttpExecutionResult;

public interface RetryService {

	HttpExecutionResult executeWithRetry(
			ApiEndpoint endpoint
	);
}