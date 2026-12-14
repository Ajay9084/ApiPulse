package com.example.ApiPulse.monitoringresult.service.Impl;

import com.example.ApiPulse.common.exception.ForbiddenException;
import com.example.ApiPulse.common.exception.ResourceNotFoundException;
import com.example.ApiPulse.monitoring.entity.Monitoring;
import com.example.ApiPulse.monitoring.repository.MonitoringRepository;
import com.example.ApiPulse.monitoringresult.dto.response.MonitoringResultResponse;
import com.example.ApiPulse.monitoringresult.entity.MonitoringResult;
import com.example.ApiPulse.monitoringresult.mapper.MonitoringResultMapper;
import com.example.ApiPulse.monitoringresult.repository.MonitoringResultRepository;
import com.example.ApiPulse.monitoringresult.service.MonitoringResultService;
import com.example.ApiPulse.user.entity.User;
import com.example.ApiPulse.user.entity.UserOrganization;
import com.example.ApiPulse.user.repository.UserOrganizationRepository;
import com.example.ApiPulse.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class MonitoringResultServiceImpl
		implements MonitoringResultService {

	private final MonitoringResultRepository monitoringResultRepository;

	private final MonitoringRepository monitoringRepository;

	private final MonitoringResultMapper monitoringResultMapper;

	private final UserRepository userRepository;

	private final UserOrganizationRepository userOrganizationRepository;

	@Override
	public MonitoringResultResponse getResultById(
			Long resultId) {

		MonitoringResult result =
				monitoringResultRepository.findById(resultId)
						.orElseThrow(() ->
								new ResourceNotFoundException(
										"Monitoring result not found with id: "
												+ resultId
								)
						);

		validateAccess(result.getMonitoring());

		return monitoringResultMapper.toResponse(result);
	}

	@Override
	public List<MonitoringResultResponse> getResultsByMonitoring(
			Long monitoringId) {

		Monitoring monitoring =
				monitoringRepository.findById(monitoringId)
						.orElseThrow(() ->
								new ResourceNotFoundException(
										"Monitoring not found with id: "
												+ monitoringId
								)
						);

		validateAccess(monitoring);

		return monitoringResultRepository
				.findByMonitoringIdOrderByCheckedAtDesc(
						monitoringId
				)
				.stream()
				.map(monitoringResultMapper::toResponse)
				.toList();
	}

	@Override
	public List<MonitoringResultResponse> getLatestResults(
			Long monitoringId) {

		Monitoring monitoring =
				monitoringRepository.findById(monitoringId)
						.orElseThrow(() ->
								new ResourceNotFoundException(
										"Monitoring not found with id: "
												+ monitoringId
								)
						);

		validateAccess(monitoring);

		return monitoringResultRepository
				.findTop10ByMonitoringIdOrderByCheckedAtDesc(
						monitoringId
				)
				.stream()
				.map(monitoringResultMapper::toResponse)
				.toList();
	}

	private void validateAccess(
			Monitoring monitoring) {

		String email =
				SecurityContextHolder
						.getContext()
						.getAuthentication()
						.getName();

		User user =
				userRepository.findByEmail(email)
						.orElseThrow(() ->
								new ResourceNotFoundException(
										"User not found"
								)
						);

		Long organizationId =
				monitoring.getEndpoint()
						.getProject()
						.getOrganization()
						.getId();

		UserOrganization membership =
				userOrganizationRepository
						.findByUserIdAndOrganizationId(
								user.getId(),
								organizationId
						)
						.orElse(null);

		if (membership == null
				|| !Boolean.TRUE.equals(
				membership.getActive())) {

			throw new ForbiddenException(
					"You do not have access to this monitoring"
			);
		}
	}
}