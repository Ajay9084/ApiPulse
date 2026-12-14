package com.example.ApiPulse.organization.controller;

import com.example.ApiPulse.common.response.ApiResponse;
import com.example.ApiPulse.organization.dto.request.CreateOrganizationRequest;
import com.example.ApiPulse.organization.dto.request.UpdateOrganizationRequest;
import com.example.ApiPulse.organization.dto.response.OrganizationResponse;
import com.example.ApiPulse.organization.service.OrganizationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;


@RestController
@RequestMapping("/api/v1/organizations")
@RequiredArgsConstructor
public class OrganizationController {

	private final OrganizationService organizationService;

	@PostMapping
	public ResponseEntity<ApiResponse<OrganizationResponse>> createOrganization(
			@Valid @RequestBody CreateOrganizationRequest request){

		OrganizationResponse response = organizationService.createOrganization(request);

		ApiResponse<OrganizationResponse> apiResponse = ApiResponse.<OrganizationResponse> builder()
				.success(true)
				.message("Organization created successfully")
				.data(response)
				.build();

		return ResponseEntity.status(HttpStatus.CREATED).body(apiResponse);
	}




	@GetMapping("/{id}")
	public ResponseEntity<ApiResponse<OrganizationResponse>> getOrganizationById(@PathVariable Long id){

		OrganizationResponse response = organizationService.getOrganizationById(id);

		ApiResponse<OrganizationResponse> apiResponse = ApiResponse.<OrganizationResponse> builder()
				.success(true)
				.message("Organization fetched successfully")
				.data(response)
				.build();

		return ResponseEntity.ok(apiResponse);
 	}



	 @GetMapping
	 public ResponseEntity<ApiResponse<List<OrganizationResponse>>> getAllOrganizations(){

		List<OrganizationResponse> response = organizationService.getAllOrganization();

		ApiResponse<List<OrganizationResponse>> apiResponse = ApiResponse.<List<OrganizationResponse>> builder()
				.success(true)
				.message("Organization fetched successfully")
				.data(response)
				.build();

		return ResponseEntity.ok(apiResponse);
	 }




	 @PatchMapping("/{id}")
	public ResponseEntity<ApiResponse<OrganizationResponse>> updateOrganization(
			 @PathVariable Long id, @Valid @RequestBody UpdateOrganizationRequest request){

		OrganizationResponse response = organizationService.updateOrganization(id, request);

		ApiResponse<OrganizationResponse> apiResponse = ApiResponse.<OrganizationResponse> builder()
				.success(true)
				.message("Organization updated successfully")
				.data(response)
				.build();

		return ResponseEntity.ok(apiResponse);
	 }



	 @DeleteMapping("/{id}")
	public ResponseEntity<ApiResponse<Void>> deleteOrganization(
			@PathVariable Long id){

		organizationService.deleteOrganization(id);

		ApiResponse<Void> apiResponse = ApiResponse.<Void>builder()
				.success(true)
				.message("Organization deleted successfully")
				.data(null)
				.build();

		return ResponseEntity.ok(apiResponse);
	 }

}
