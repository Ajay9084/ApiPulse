package com.example.ApiPulse.common.response;

import lombok.*;

import java.time.LocalDateTime;


@Getter
@Builder
@ToString
@AllArgsConstructor
public class ApiResponse<T> {

	private final boolean  success;

	private final int status;

	private final String message;

	private final T data;

	@Builder.Default
	private final LocalDateTime timestamp = LocalDateTime.now();
}