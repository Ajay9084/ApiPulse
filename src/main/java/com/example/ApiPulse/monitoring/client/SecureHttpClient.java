
package com.example.ApiPulse.monitoring.client;

import com.example.ApiPulse.common.security.UrlSecurityValidator;

import org.apache.hc.client5.http.DnsResolver;
import org.apache.hc.client5.http.classic.methods.HttpUriRequestBase;
import org.apache.hc.client5.http.config.ConnectionConfig;
import org.apache.hc.client5.http.config.RequestConfig;
import org.apache.hc.client5.http.impl.classic.CloseableHttpClient;
import org.apache.hc.client5.http.impl.classic.CloseableHttpResponse;
import org.apache.hc.client5.http.impl.classic.HttpClients;
import org.apache.hc.client5.http.impl.io.PoolingHttpClientConnectionManager;
import org.apache.hc.client5.http.impl.io.PoolingHttpClientConnectionManagerBuilder;
import org.apache.hc.core5.http.HttpEntity;
import org.apache.hc.core5.http.ContentType;
import org.apache.hc.core5.http.io.entity.StringEntity;
import org.apache.hc.core5.util.Timeout;

import org.springframework.stereotype.Component;

import java.io.IOException;
import java.io.InputStream;
import java.net.InetAddress;
import java.net.URI;
import java.net.UnknownHostException;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

@Component
public class SecureHttpClient {

	private static final int MAX_REDIRECTS = 5;
	private static final int MAX_RESPONSE_SIZE = 1024 * 1024;

	private static final long CONNECT_TIMEOUT_MS = 5000;

	private final UrlSecurityValidator urlSecurityValidator;

	public SecureHttpClient(
			UrlSecurityValidator urlSecurityValidator) {
		this.urlSecurityValidator = urlSecurityValidator;
	}

	public SecureHttpResponse execute(
			String method,
			String url,
			Map<String, String> headers,
			String requestBody,
			long timeoutMs) throws IOException {

		if (url == null || url.isBlank()) {
			throw new IllegalArgumentException("URL cannot be empty");
		}

		if (method == null || method.isBlank()) {
			throw new IllegalArgumentException("HTTP method cannot be empty");
		}

		long effectiveTimeout = Math.max(1L, timeoutMs);

		URI currentUri;

		try {
			currentUri = new URI(url.trim()).normalize();
		} catch (Exception exception) {
			throw new IllegalArgumentException("Invalid URL", exception);
		}

		String currentMethod = method.toUpperCase(Locale.ROOT);
		String currentBody = requestBody;

		Map<String, String> currentHeaders =
				headers == null ? new HashMap<>() : new HashMap<>(headers);

		int redirectCount = 0;

		while (true) {

			// Validate URL before every connection.
			urlSecurityValidator.validateUrl(currentUri.toString());

			String rawHost = currentUri.getHost();

			if (rawHost == null || rawHost.isBlank()) {
				throw new IllegalArgumentException("Invalid URL hostname");
			}

			final String pinnedHost = normalizeHost(rawHost);

			// Resolve and validate the addresses used for this connection.
			InetAddress[] validatedAddresses =
					urlSecurityValidator.resolveValidatedAddresses(pinnedHost);

			// Pin DNS resolution to the validated addresses.
			DnsResolver pinnedDnsResolver = new DnsResolver() {

				@Override
				public InetAddress[] resolve(String requestedHost)
						throws UnknownHostException {

					if (!requestedHost.equalsIgnoreCase(pinnedHost)) {
						throw new UnknownHostException(
								"Unexpected hostname: " + requestedHost
						);
					}

					return validatedAddresses.clone();
				}

				@Override
				public String resolveCanonicalHostname(String requestedHost)
						throws UnknownHostException {

					if (!requestedHost.equalsIgnoreCase(pinnedHost)) {
						throw new UnknownHostException(
								"Unexpected hostname: " + requestedHost
						);
					}

					return pinnedHost;
				}
			};

			long connectTimeout = Math.min(
					CONNECT_TIMEOUT_MS,
					effectiveTimeout
			);

			RequestConfig requestConfig = RequestConfig.custom()
					.setResponseTimeout(
							Timeout.ofMilliseconds(effectiveTimeout)
					)
					.setConnectionRequestTimeout(
							Timeout.ofMilliseconds(connectTimeout)
					)
					.build();

			ConnectionConfig connectionConfig =
					ConnectionConfig.custom()
							.setConnectTimeout(
									Timeout.ofMilliseconds(connectTimeout)
							)
							.build();

			PoolingHttpClientConnectionManager connectionManager =
					PoolingHttpClientConnectionManagerBuilder.create()
							.setDnsResolver(pinnedDnsResolver)
							.setDefaultConnectionConfig(connectionConfig)
							.build();

			try (CloseableHttpClient httpClient =
						 HttpClients.custom()
								 .setConnectionManager(connectionManager)
								 .setDefaultRequestConfig(requestConfig)
								 .disableRedirectHandling()
								 .build()) {

				HttpUriRequestBase request =
						new HttpUriRequestBase(currentMethod, currentUri);

				request.setHeader(
						"User-Agent",
						"ApiPulse-Monitor/1.0"
				);

				// Prevent headers that could interfere with routing.
				currentHeaders.forEach((name, value) -> {

					if (name == null || value == null) {
						return;
					}

					if (name.equalsIgnoreCase("Host")
							|| name.equalsIgnoreCase("Content-Length")
							|| name.equalsIgnoreCase("Transfer-Encoding")
							|| name.equalsIgnoreCase("Connection")
							|| name.equalsIgnoreCase("Proxy-Authorization")) {
						return;
					}

					request.setHeader(name, value);
				});

				if (currentBody != null
						&& !currentBody.isBlank()
						&& !currentMethod.equals("GET")
						&& !currentMethod.equals("DELETE")
						&& !currentMethod.equals("HEAD")) {

					request.setEntity(
							new StringEntity(
									currentBody,
									(ContentType) null
							)
					);
				}

				try (CloseableHttpResponse response =
							 httpClient.execute(request)) {

					int statusCode = response.getCode();

					// Handle redirects manually.
					if (isRedirect(statusCode)) {

						if (redirectCount >= MAX_REDIRECTS) {
							throw new IOException(
									"Maximum redirect limit exceeded"
							);
						}

						if (response.getFirstHeader("Location") == null) {
							throw new IOException(
									"Redirect response has no Location header"
							);
						}

						String location = response
								.getFirstHeader("Location")
								.getValue();

						URI redirectUri;

						try {
							redirectUri = currentUri
									.resolve(location)
									.normalize();
						} catch (Exception exception) {
							throw new IOException(
									"Invalid redirect destination",
									exception
							);
						}

						if (!"http".equalsIgnoreCase(redirectUri.getScheme())
								&& !"https".equalsIgnoreCase(
								redirectUri.getScheme())) {
							throw new IOException(
									"Unsupported redirect protocol"
							);
						}

						if ("https".equalsIgnoreCase(currentUri.getScheme())
								&& "http".equalsIgnoreCase(
								redirectUri.getScheme())) {
							throw new IOException(
									"HTTPS to HTTP redirects are not allowed"
							);
						}

						// Do not forward sensitive headers across origins.
						if (!sameOrigin(currentUri, redirectUri)) {
							currentHeaders.entrySet().removeIf(entry ->
									entry.getKey().equalsIgnoreCase("Authorization")
											|| entry.getKey().equalsIgnoreCase("Cookie")
											|| entry.getKey().equalsIgnoreCase("Proxy-Authorization")
							);
						}

						// Follow common browser-compatible redirect semantics.
						if (statusCode == 303
								&& !currentMethod.equals("HEAD")) {
							currentMethod = "GET";
							currentBody = null;
						} else if ((statusCode == 301 || statusCode == 302)
								&& currentMethod.equals("POST")) {
							currentMethod = "GET";
							currentBody = null;
						}

						currentUri = redirectUri;
						redirectCount++;

						continue;
					}

					String responseBody =
							readResponseBody(response.getEntity());

					return new SecureHttpResponse(
							statusCode,
							responseBody,
							currentUri.toString(),
							redirectCount
					);
				}
			}
		}
	}

	private String normalizeHost(String host) {

		String normalized = host.toLowerCase(Locale.ROOT);

		if (normalized.startsWith("[")
				&& normalized.endsWith("]")) {

			normalized = normalized.substring(
					1,
					normalized.length() - 1
			);
		}

		return normalized;
	}

	private boolean sameOrigin(URI first, URI second) {

		int firstPort = first.getPort() == -1
				? defaultPort(first.getScheme())
				: first.getPort();

		int secondPort = second.getPort() == -1
				? defaultPort(second.getScheme())
				: second.getPort();

		return first.getScheme().equalsIgnoreCase(second.getScheme())
				&& first.getHost().equalsIgnoreCase(second.getHost())
				&& firstPort == secondPort;
	}

	private int defaultPort(String scheme) {

		return "https".equalsIgnoreCase(scheme) ? 443 : 80;
	}

	private boolean isRedirect(int statusCode) {

		return statusCode == 301
				|| statusCode == 302
				|| statusCode == 303
				|| statusCode == 307
				|| statusCode == 308;
	}

	private String readResponseBody(HttpEntity entity)
			throws IOException {

		if (entity == null) {
			return "";
		}

		try (InputStream inputStream = entity.getContent()) {

			byte[] body = inputStream.readNBytes(
					MAX_RESPONSE_SIZE + 1
			);

			if (body.length > MAX_RESPONSE_SIZE) {
				throw new IOException(
						"Response body exceeds maximum allowed size"
				);
			}

			return new String(
					body,
					StandardCharsets.UTF_8
			);
		}
	}

	public record SecureHttpResponse(
			int statusCode,
			String body,
			String finalUrl,
			int redirectsFollowed
	) {
	}
}
