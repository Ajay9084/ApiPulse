package com.example.ApiPulse.apiendpoint.service;

import com.example.ApiPulse.apiendpoint.dto.request.CreateApiEndpointRequest;
import com.example.ApiPulse.apiendpoint.dto.request.UpdateApiEndpointRequest;
import com.example.ApiPulse.apiendpoint.dto.response.ApiEndpointResponse;

import java.util.List;

public interface ApiEndpointService {

	ApiEndpointResponse createEndpoint(
			Long projectId,
			CreateApiEndpointRequest request
	);

	List<ApiEndpointResponse> getEndpointsByProject(
			Long projectId
	);

	ApiEndpointResponse getEndpointById(
			Long endpointId
	);

	ApiEndpointResponse updateEndpoint(
			Long endpointId,
			UpdateApiEndpointRequest request
	);

	void deleteEndpoint(
			Long endpointId
	);
}