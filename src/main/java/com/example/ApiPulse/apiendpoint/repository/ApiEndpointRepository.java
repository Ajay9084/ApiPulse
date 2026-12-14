package com.example.ApiPulse.apiendpoint.repository;

import com.example.ApiPulse.apiendpoint.entity.ApiEndpoint;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ApiEndpointRepository
		extends JpaRepository<ApiEndpoint, Long> {

	List<ApiEndpoint> findByProjectId(Long projectId);

	boolean existsByProjectIdAndName(
			Long projectId,
			String name
	);

	boolean existsByProjectIdAndNameAndIdNot(
			Long projectId,
			String name,
			Long id
	);
}