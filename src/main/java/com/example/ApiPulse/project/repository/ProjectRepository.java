package com.example.ApiPulse.project.repository;

import com.example.ApiPulse.project.entity.Project;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ProjectRepository extends JpaRepository<Project, Long> {

	List<Project> findByOrganizationId(Long organizationId);

	boolean existsByOrganizationIdAndName(
			Long organizationId,
			String name
	);
}