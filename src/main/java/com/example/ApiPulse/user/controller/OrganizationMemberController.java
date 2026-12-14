package com.example.ApiPulse.user.controller;

import com.example.ApiPulse.common.response.ApiResponse;
import com.example.ApiPulse.user.dto.response.OrganizationMemberResponse;
import com.example.ApiPulse.user.service.OrganizationMemberService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/organizations")
@RequiredArgsConstructor
public class OrganizationMemberController {

	private final OrganizationMemberService organizationMemberService;

	@GetMapping("/{organizationId}/members")
	public ResponseEntity<ApiResponse<List<OrganizationMemberResponse>>> getMembers(
			@PathVariable Long organizationId) {

		List<OrganizationMemberResponse> response =
				organizationMemberService.getMembers(organizationId);

		ApiResponse<List<OrganizationMemberResponse>> apiResponse =
				ApiResponse.<List<OrganizationMemberResponse>>builder()
						.success(true)
						.message("Organization members fetched successfully")
						.data(response)
						.build();

		return ResponseEntity.ok(apiResponse);
	}
}