package com.example.ApiPulse.project.service;

import com.example.ApiPulse.project.dto.request.CreateProjectRequest;
import com.example.ApiPulse.project.dto.request.UpdateProjectRequest;
import com.example.ApiPulse.project.dto.response.ProjectResponse;

import java.util.List;

public interface ProjectService {

	ProjectResponse createProject(CreateProjectRequest request);

	ProjectResponse getProjectById(Long id);

	List<ProjectResponse> getAllProjects();

	List<ProjectResponse> getProjectsByOrganization(Long organizationId);

	ProjectResponse updateProject(
			Long id,
			UpdateProjectRequest request
	);

	void deleteProject(Long id);
}