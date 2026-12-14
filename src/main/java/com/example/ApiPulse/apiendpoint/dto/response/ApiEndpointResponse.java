package com.example.ApiPulse.apiendpoint.dto.response;

import com.example.ApiPulse.common.enums.HttpMethod;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class ApiEndpointResponse {

	private Long id;

	private Long projectId;

	private String name;

	private String url;

	private HttpMethod method;

	private String headers;

	private String requestBody;

	private Integer expectedStatusCode;

	private Integer timeout;

	private Boolean active;
}