package com.example.ApiPulse.project.mapper;

import com.example.ApiPulse.organization.entity.Organization;
import com.example.ApiPulse.project.dto.request.CreateProjectRequest;
import com.example.ApiPulse.project.dto.request.UpdateProjectRequest;
import com.example.ApiPulse.project.dto.response.ProjectResponse;
import com.example.ApiPulse.project.entity.Project;
import org.springframework.stereotype.Component;

@Component
public class ProjectMapper {

	public Project toEntity(
			CreateProjectRequest request,
			Organization organization) {

		return Project.builder()
				.organization(organization)
				.name(request.getName())
				.description(request.getDescription())
				.active(true)
				.build();
	}

	public ProjectResponse toResponse(Project project) {

		return ProjectResponse.builder()
				.id(project.getId())
				.organizationId(
						project.getOrganization().getId()
				)
				.name(project.getName())
				.description(project.getDescription())
				.active(project.getActive())
				.build();
	}

	public void updateEntity(
			Project project,
			UpdateProjectRequest request) {

		if (request.getName() != null) {
			project.setName(request.getName());
		}

		if (request.getDescription() != null) {
			project.setDescription(request.getDescription());
		}

		if (request.getActive() != null) {
			project.setActive(request.getActive());
		}
	}
}