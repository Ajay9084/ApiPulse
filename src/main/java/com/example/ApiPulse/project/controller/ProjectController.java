package com.example.ApiPulse.project.controller;

import com.example.ApiPulse.common.response.ApiResponse;
import com.example.ApiPulse.project.dto.request.CreateProjectRequest;
import com.example.ApiPulse.project.dto.request.UpdateProjectRequest;
import com.example.ApiPulse.project.dto.response.ProjectResponse;
import com.example.ApiPulse.project.service.ProjectService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/projects")
@RequiredArgsConstructor
public class ProjectController {

	private final ProjectService projectService;

	@PostMapping
	public ResponseEntity<ApiResponse<ProjectResponse>> createProject(
			@Valid @RequestBody CreateProjectRequest request) {

		ProjectResponse response =
				projectService.createProject(request);

		return ResponseEntity
				.status(HttpStatus.CREATED)
				.body(
						ApiResponse.<ProjectResponse>builder()
								.success(true)
								.message("Project created successfully")
								.data(response)
								.build()
				);
	}

	@GetMapping("/{id}")
	public ResponseEntity<ApiResponse<ProjectResponse>> getProjectById(
			@PathVariable Long id) {

		ProjectResponse response =
				projectService.getProjectById(id);

		return ResponseEntity.ok(
				ApiResponse.<ProjectResponse>builder()
						.success(true)
						.message("Project fetched successfully")
						.data(response)
						.build()
		);
	}

	@GetMapping
	public ResponseEntity<ApiResponse<List<ProjectResponse>>> getAllProjects() {

		List<ProjectResponse> response =
				projectService.getAllProjects();

		return ResponseEntity.ok(
				ApiResponse.<List<ProjectResponse>>builder()
						.success(true)
						.message("Projects fetched successfully")
						.data(response)
						.build()
		);
	}

	@GetMapping("/organization/{organizationId}")
	public ResponseEntity<ApiResponse<List<ProjectResponse>>>
	getProjectsByOrganization(
			@PathVariable Long organizationId) {

		List<ProjectResponse> response =
				projectService.getProjectsByOrganization(
						organizationId
				);

		return ResponseEntity.ok(
				ApiResponse.<List<ProjectResponse>>builder()
						.success(true)
						.message("Projects fetched successfully")
						.data(response)
						.build()
		);
	}

	@PatchMapping("/{id}")
	public ResponseEntity<ApiResponse<ProjectResponse>> updateProject(
			@PathVariable Long id,
			@Valid @RequestBody UpdateProjectRequest request) {

		ProjectResponse response =
				projectService.updateProject(id, request);

		return ResponseEntity.ok(
				ApiResponse.<ProjectResponse>builder()
						.success(true)
						.message("Project updated successfully")
						.data(response)
						.build()
		);
	}

	@DeleteMapping("/{id}")
	public ResponseEntity<ApiResponse<Void>> deleteProject(
			@PathVariable Long id) {

		projectService.deleteProject(id);

		return ResponseEntity.ok(
				ApiResponse.<Void>builder()
						.success(true)
						.message("Project deleted successfully")
						.data(null)
						.build()
		);
	}
}