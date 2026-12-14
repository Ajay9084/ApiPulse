package com.example.ApiPulse.retry.Impl;

import com.example.ApiPulse.apiendpoint.entity.ApiEndpoint;
import com.example.ApiPulse.monitoring.executor.HttpExecutionResult;
import com.example.ApiPulse.monitoring.executor.HttpExecutionService;
import com.example.ApiPulse.retry.RetryService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class RetryServiceImpl implements RetryService {

	private final HttpExecutionService httpExecutionService;

	@Value("${app.monitoring.retry.max-attempts:3}")
	private int maxAttempts;

	@Value("${app.monitoring.retry.delay-ms:1000}")
	private long retryDelayMs;

	@Override
	public HttpExecutionResult executeWithRetry(
			ApiEndpoint endpoint) {

		HttpExecutionResult result = null;

		for (int attempt = 1;
			 attempt <= maxAttempts;
			 attempt++) {

			log.info(
					"Executing endpoint {} - attempt {}/{}",
					endpoint.getId(),
					attempt,
					maxAttempts
			);

			result =
					httpExecutionService.execute(endpoint);

			if (Boolean.TRUE.equals(
					result.getSuccess())) {

				return result;
			}

			if (attempt < maxAttempts) {

				log.warn(
						"Endpoint {} failed on attempt {}. Retrying...",
						endpoint.getId(),
						attempt
				);

				try {
					Thread.sleep(retryDelayMs);
				} catch (InterruptedException exception) {

					Thread.currentThread().interrupt();

					return result;
				}
			}
		}

		return result;
	}
}