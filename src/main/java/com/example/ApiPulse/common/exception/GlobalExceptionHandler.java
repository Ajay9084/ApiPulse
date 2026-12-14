package com.example.ApiPulse.common.exception;

import com.example.ApiPulse.common.response.ApiResponse;
import com.fasterxml.jackson.databind.exc.InvalidFormatException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.NoHandlerFoundException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import java.util.Arrays;
import java.util.stream.Collectors;

@RestControllerAdvice
public class GlobalExceptionHandler {

	/**
	 * Handles resources that could not be found.
	 */
	@ExceptionHandler(ResourceNotFoundException.class)
	public ResponseEntity<ApiResponse<Object>> handleResourceNotFound(
			ResourceNotFoundException ex) {

		return buildResponse(
				HttpStatus.NOT_FOUND,
				ex.getMessage()
		);
	}


	/**
	 * Handles bad request errors thrown by the application.
	 */
	@ExceptionHandler(BadRequestException.class)
	public ResponseEntity<ApiResponse<Object>> handleBadRequest(
			BadRequestException ex) {

		return buildResponse(
				HttpStatus.BAD_REQUEST,
				ex.getMessage()
		);
	}


	/**
	 * Handles duplicate resource errors.
	 */
	@ExceptionHandler(DuplicateResourceException.class)
	public ResponseEntity<ApiResponse<Object>> handleDuplicateResource(
			DuplicateResourceException ex) {

		return buildResponse(
				HttpStatus.CONFLICT,
				ex.getMessage()
		);
	}


	/**
	 * Handles authorization/organization access errors.
	 */
	@ExceptionHandler(ForbiddenException.class)
	public ResponseEntity<ApiResponse<Object>> handleForbiddenException(
			ForbiddenException ex) {

		return buildResponse(
				HttpStatus.FORBIDDEN,
				ex.getMessage()
		);
	}


	/**
	 * Handles validation errors from @Valid request bodies.
	 *
	 * Example:
	 * firstName: First name is required
	 */
	@ExceptionHandler(MethodArgumentNotValidException.class)
	public ResponseEntity<ApiResponse<Object>> handleValidationException(
			MethodArgumentNotValidException ex) {

		String message = ex.getBindingResult()
				.getFieldErrors()
				.stream()
				.map(error ->
						error.getField() + ": " + error.getDefaultMessage()
				)
				.findFirst()
				.orElse("Invalid request");

		return buildResponse(
				HttpStatus.BAD_REQUEST,
				message
		);
	}


	/**
	 * Handles malformed JSON and invalid JSON field values.
	 *
	 * Example:
	 * "role": ""
	 *
	 * or:
	 * "organizationId": "abc"
	 */
	@ExceptionHandler(HttpMessageNotReadableException.class)
	public ResponseEntity<ApiResponse<Object>> handleInvalidRequestBody(
			HttpMessageNotReadableException ex) {

		Throwable cause = ex.getCause();

		if (cause instanceof InvalidFormatException invalidFormatException) {

			String fieldName = invalidFormatException
					.getPath()
					.stream()
					.findFirst()
					.map(reference -> reference.getFieldName())
					.orElse("field");

			Class<?> targetType = invalidFormatException.getTargetType();

			/*
			 * Handle enum values such as:
			 *
			 * "role": ""
			 * "role": "ADMIN"
			 */
			if (targetType.isEnum()) {

				Object[] allowedValues =
						targetType.getEnumConstants();

				String allowed =
						Arrays.stream(allowedValues)
								.map(Object::toString)
								.collect(Collectors.joining(", "));

				return buildResponse(
						HttpStatus.BAD_REQUEST,
						"Invalid value for field '"
								+ fieldName
								+ "'. Allowed values: "
								+ allowed
				);
			}

			return buildResponse(
					HttpStatus.BAD_REQUEST,
					"Invalid value for field '"
							+ fieldName
							+ "'"
			);
		}

		return buildResponse(
				HttpStatus.BAD_REQUEST,
				"Invalid request body"
		);
	}


	/**
	 * Handles invalid path-variable or request-parameter types.
	 *
	 * Example:
	 *
	 * GET /api/v1/organizations/abc
	 *
	 * when id is expected to be Long.
	 */
	@ExceptionHandler(MethodArgumentTypeMismatchException.class)
	public ResponseEntity<ApiResponse<Object>> handleTypeMismatch(
			MethodArgumentTypeMismatchException ex) {

		return buildResponse(
				HttpStatus.BAD_REQUEST,
				"Invalid value for parameter: " + ex.getName()
		);
	}


	/**
	 * Handles endpoints that do not exist.
	 */
	@ExceptionHandler(NoHandlerFoundException.class)
	public ResponseEntity<ApiResponse<Object>> handleNoHandlerFound(
			NoHandlerFoundException ex) {

		return buildResponse(
				HttpStatus.NOT_FOUND,
				"Endpoint not found"
		);
	}


	/**
	 * Handles Spring Boot requests where the requested endpoint
	 * cannot be found as a resource.
	 */
	@ExceptionHandler(NoResourceFoundException.class)
	public ResponseEntity<ApiResponse<Object>> handleNoResourceFound(
			NoResourceFoundException ex) {

		return buildResponse(
				HttpStatus.NOT_FOUND,
				"Endpoint not found"
		);
	}


	/**
	 * Handles requests where the HTTP method is not supported.
	 *
	 * Example:
	 *
	 * POST /api/v1/users/1
	 *
	 * when only GET is supported.
	 */
	@ExceptionHandler(HttpRequestMethodNotSupportedException.class)
	public ResponseEntity<ApiResponse<Object>> handleMethodNotSupported(
			HttpRequestMethodNotSupportedException ex) {

		return buildResponse(
				HttpStatus.METHOD_NOT_ALLOWED,
				"HTTP method '"
						+ ex.getMethod()
						+ "' is not supported for this endpoint"
		);
	}


	/**
	 * Handles unexpected server-side exceptions.
	 *
	 * Genuine application/server errors still return 500.
	 */
	@ExceptionHandler(Exception.class)
	public ResponseEntity<ApiResponse<Object>> handleGenericException(
			Exception ex) {

		return buildResponse(
				HttpStatus.INTERNAL_SERVER_ERROR,
				"An unexpected error occurred."
		);
	}


	/**
	 * Creates a standard API response.
	 */
	private ResponseEntity<ApiResponse<Object>> buildResponse(
			HttpStatus status,
			String message) {

		ApiResponse<Object> response = ApiResponse.builder()
				.success(false)
				.status(status.value())
				.message(message)
				.data(null)
				.build();

		return ResponseEntity
				.status(status)
				.body(response);
	}
}