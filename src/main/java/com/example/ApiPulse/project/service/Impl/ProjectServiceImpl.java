package com.example.ApiPulse.project.service.Impl;

import com.example.ApiPulse.common.exception.DuplicateResourceException;
import com.example.ApiPulse.common.exception.ResourceNotFoundException;
import com.example.ApiPulse.organization.entity.Organization;
import com.example.ApiPulse.organization.repository.OrganizationRepository;
import com.example.ApiPulse.project.dto.request.CreateProjectRequest;
import com.example.ApiPulse.project.dto.request.UpdateProjectRequest;
import com.example.ApiPulse.project.dto.response.ProjectResponse;
import com.example.ApiPulse.project.entity.Project;
import com.example.ApiPulse.project.mapper.ProjectMapper;
import com.example.ApiPulse.project.repository.ProjectRepository;
import com.example.ApiPulse.project.service.ProjectService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class ProjectServiceImpl implements ProjectService {

	private final ProjectRepository projectRepository;

	private final OrganizationRepository organizationRepository;

	private final ProjectMapper projectMapper;

	@Override
	public ProjectResponse createProject(
			CreateProjectRequest request) {

		Organization organization =
				organizationRepository.findById(
						request.getOrganizationId()
				).orElseThrow(() ->
						new ResourceNotFoundException(
								"Organization not found with id: "
										+ request.getOrganizationId()
						)
				);

		if (projectRepository.existsByOrganizationIdAndName(
				request.getOrganizationId(),
				request.getName())) {

			throw new DuplicateResourceException(
					"Project already exists in this organization"
			);
		}

		Project project =
				projectMapper.toEntity(
						request,
						organization
				);

		Project savedProject =
				projectRepository.save(project);

		return projectMapper.toResponse(savedProject);
	}

	@Override
	@Transactional(readOnly = true)
	public ProjectResponse getProjectById(Long id) {

		Project project =
				projectRepository.findById(id)
						.orElseThrow(() ->
								new ResourceNotFoundException(
										"Project not found with id: " + id
								)
						);

		return projectMapper.toResponse(project);
	}

	@Override
	@Transactional(readOnly = true)
	public List<ProjectResponse> getAllProjects() {

		return projectRepository.findAll()
				.stream()
				.map(projectMapper::toResponse)
				.toList();
	}

	@Override
	@Transactional(readOnly = true)
	public List<ProjectResponse> getProjectsByOrganization(
			Long organizationId) {

		return projectRepository
				.findByOrganizationId(organizationId)
				.stream()
				.map(projectMapper::toResponse)
				.toList();
	}

	@Override
	public ProjectResponse updateProject(
			Long id,
			UpdateProjectRequest request) {

		Project project =
				projectRepository.findById(id)
						.orElseThrow(() ->
								new ResourceNotFoundException(
										"Project not found with id: " + id
								)
						);

		projectMapper.updateEntity(
				project,
				request
		);

		return projectMapper.toResponse(project);
	}

	@Override
	public void deleteProject(Long id) {

		Project project =
				projectRepository.findById(id)
						.orElseThrow(() ->
								new ResourceNotFoundException(
										"Project not found with id: " + id
								)
						);

		projectRepository.delete(project);
	}
}