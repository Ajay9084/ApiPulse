
package com.example.ApiPulse.common.security;

import com.example.ApiPulse.common.exception.BadRequestException;
import org.springframework.stereotype.Component;

import java.net.IDN;
import java.net.InetAddress;
import java.net.URI;
import java.net.UnknownHostException;
import java.util.Locale;

@Component
public class UrlSecurityValidator {

	public void validateUrl(String url) {

		if (url == null || url.isBlank()) {
			throw new BadRequestException("URL cannot be empty");
		}

		try {
			URI uri = new URI(url.trim());

			// 1. Validate scheme
			String scheme = uri.getScheme();

			if (scheme == null ||
					(!scheme.equalsIgnoreCase("http")
							&& !scheme.equalsIgnoreCase("https"))) {
				throw new BadRequestException(
						"Only HTTP and HTTPS URLs are allowed"
				);
			}

			// 2. Reject embedded credentials
			if (uri.getRawUserInfo() != null) {
				throw new BadRequestException(
						"URLs containing username or password are not allowed"
				);
			}

			// 3. Validate hostname
			String host = uri.getHost();

			if (host == null || host.isBlank()) {
				throw new BadRequestException(
						"Invalid URL: hostname is missing"
				);
			}

			// 4. Validate port
			int port = uri.getPort();

			if (port != -1 && (port < 1 || port > 65535)) {
				throw new BadRequestException("Invalid URL port");
			}

			host = host.toLowerCase(Locale.ROOT);

			// Remove IPv6 brackets if present
			if (host.startsWith("[") && host.endsWith("]")) {
				host = host.substring(1, host.length() - 1);
			}

			// 5. Validate hostname
			validateHostname(host);

			// 6. Normalize internationalized domain names
			String normalizedHost = host.contains(":")
					? host
					: IDN.toASCII(host, IDN.USE_STD3_ASCII_RULES);

			// 7. Validate IP addresses and DNS resolution
			validateHostAddresses(normalizedHost);

		} catch (BadRequestException exception) {
			throw exception;

		} catch (Exception exception) {
			throw new BadRequestException(
					"Invalid or unsafe URL: " + url
			);
		}
	}

	private void validateHostname(String host) {

		String normalized = host.toLowerCase(Locale.ROOT);

		// Reject IPv6 zone identifiers
		if (normalized.contains("%")) {
			throw new BadRequestException(
					"IPv6 zone identifiers are not allowed"
			);
		}

		// Block localhost and internal hostnames
		if (normalized.equals("localhost")
				|| normalized.endsWith(".localhost")
				|| normalized.endsWith(".local")
				|| normalized.endsWith(".internal")
				|| normalized.equals("metadata")
				|| normalized.equals("metadata.google.internal")
				|| normalized.equals("metadata.google")
				|| normalized.equals("metadata.azure.internal")
				|| normalized.equals("instance-data")) {

			throw new BadRequestException(
					"Local and internal hostnames are not allowed"
			);
		}

		// IPv6 literals are validated separately
		if (normalized.contains(":")) {
			return;
		}

		// Reject invalid hostname characters
		if (!normalized.matches("[a-z0-9.-]+")) {
			throw new BadRequestException("Invalid hostname");
		}

		// Handle fully qualified domain names
		String domain = normalized.endsWith(".")
				? normalized.substring(0, normalized.length() - 1)
				: normalized;

		if (domain.isBlank()
				|| domain.startsWith(".")
				|| domain.contains("..")
				|| domain.length() > 253) {

			throw new BadRequestException("Invalid hostname");
		}

		String[] labels = domain.split("\\.");

		for (String label : labels) {

			if (label.isBlank()
					|| label.length() > 63
					|| label.startsWith("-")
					|| label.endsWith("-")) {

				throw new BadRequestException("Invalid hostname");
			}
		}

		// Reject non-standard numeric IP representations
		// such as integer or hexadecimal IP formats.
		if (normalized.matches("(?i)(0x[0-9a-f]+|[0-9]+)(\\.(0x[0-9a-f]+|[0-9]+))*")
				&& !normalized.matches("[0-9.]+")) {

			throw new BadRequestException(
					"Non-standard IP address formats are not allowed"
			);
		}
	}

	private void validateHostAddresses(String host)
			throws UnknownHostException {

		// Strict IPv4 validation
		if (host.matches("[0-9.]+")) {

			byte[] ipv4 = parseIpv4(host);

			if (isUnsafeIpv4(ipv4)) {
				throw new BadRequestException(
						"Private or restricted IPv4 addresses are not allowed"
				);
			}

			return;
		}

		// Resolve DNS or parse IPv6 literal
		InetAddress[] addresses = InetAddress.getAllByName(host);

		if (addresses.length == 0) {
			throw new BadRequestException(
					"Hostname could not be resolved"
			);
		}

		// Reject hostname if ANY resolved address is unsafe
		for (InetAddress address : addresses) {

			if (isUnsafeAddress(address)) {
				throw new BadRequestException(
						"URL resolves to a private or restricted IP address"
				);
			}
		}
	}

	private byte[] parseIpv4(String host) {

		String[] parts = host.split("\\.", -1);

		if (parts.length != 4) {
			throw new BadRequestException("Invalid IPv4 address");
		}

		byte[] bytes = new byte[4];

		for (int i = 0; i < 4; i++) {

			if (parts[i].isEmpty()
					|| !parts[i].matches("\\d{1,3}")) {

				throw new BadRequestException("Invalid IPv4 address");
			}

			int value;

			try {
				value = Integer.parseInt(parts[i]);
			} catch (NumberFormatException exception) {
				throw new BadRequestException("Invalid IPv4 address");
			}

			if (value > 255) {
				throw new BadRequestException("Invalid IPv4 address");
			}

			bytes[i] = (byte) value;
		}

		return bytes;
	}

	private boolean isUnsafeAddress(InetAddress address) {

		byte[] bytes = address.getAddress();

		// Handle IPv4-mapped IPv6 addresses
		if (bytes.length == 16 && isIpv4Mapped(bytes)) {

			byte[] ipv4 = new byte[4];

			System.arraycopy(bytes, 12, ipv4, 0, 4);

			return isUnsafeIpv4(ipv4);
		}

		// Java's built-in address checks
		if (address.isAnyLocalAddress()
				|| address.isLoopbackAddress()
				|| address.isLinkLocalAddress()
				|| address.isSiteLocalAddress()
				|| address.isMulticastAddress()) {

			return true;
		}

		if (bytes.length == 4) {
			return isUnsafeIpv4(bytes);
		}

		if (bytes.length == 16) {
			return isUnsafeIpv6(bytes);
		}

		return true;
	}

	private boolean isUnsafeIpv4(byte[] ip) {

		int a = ip[0] & 0xFF;
		int b = ip[1] & 0xFF;
		int c = ip[2] & 0xFF;

		return a == 0
				|| a == 10
				|| a == 127
				|| (a == 100 && b >= 64 && b <= 127)
				|| (a == 169 && b == 254)
				|| (a == 172 && b >= 16 && b <= 31)
				|| (a == 192 && b == 0)
				|| (a == 192 && b == 168)
				|| (a == 192 && b == 88 && c == 99)
				|| (a == 198 && (b == 18 || b == 19))
				|| (a == 198 && b == 51 && c == 100)
				|| (a == 203 && b == 0 && c == 113)
				|| a >= 224;
	}

	private boolean isUnsafeIpv6(byte[] ip) {

		// Allow only IPv6 global-unicast space: 2000::/3
		if ((ip[0] & 0xE0) != 0x20) {
			return true;
		}

		int second = ip[1] & 0xFF;
		int third = ip[2] & 0xFF;
		int fourth = ip[3] & 0xFF;

		// Documentation range: 2001:db8::/32
		if ((ip[0] & 0xFF) == 0x20
				&& second == 0x01
				&& third == 0x0D
				&& fourth == 0xB8) {
			return true;
		}

		// Teredo: 2001:0000::/32
		if ((ip[0] & 0xFF) == 0x20
				&& second == 0x01
				&& third == 0x00
				&& fourth == 0x00) {
			return true;
		}

		// Benchmarking: 2001:0002::/48
		if ((ip[0] & 0xFF) == 0x20
				&& second == 0x01
				&& third == 0x00
				&& fourth == 0x02) {
			return true;
		}

		// ORCHID: 2001:0010::/28
		if ((ip[0] & 0xFF) == 0x20
				&& second == 0x01
				&& third == 0x00
				&& (fourth & 0xF0) == 0x10) {
			return true;
		}

		// 6to4: 2002::/16
		if ((ip[0] & 0xFF) == 0x20
				&& second == 0x02) {
			return true;
		}

		return false;
	}

	private boolean isIpv4Mapped(byte[] ip) {

		for (int i = 0; i < 10; i++) {

			if (ip[i] != 0) {
				return false;
			}
		}

		return ip[10] == (byte) 0xFF
				&& ip[11] == (byte) 0xFF;
	}


	public InetAddress[] resolveValidatedAddresses(String host)
			throws UnknownHostException {

		if (host == null || host.isBlank()) {
			throw new BadRequestException("Hostname cannot be empty");
		}

		// Strictly parse IPv4 literals.
		if (host.matches("[0-9.]+")) {

			byte[] ipv4 = parseIpv4(host);

			if (isUnsafeIpv4(ipv4)) {
				throw new BadRequestException(
						"Private or restricted IPv4 addresses are not allowed"
				);
			}

			return new InetAddress[]{
					InetAddress.getByAddress(ipv4)
			};
		}

		InetAddress[] addresses = InetAddress.getAllByName(host);

		if (addresses.length == 0) {
			throw new BadRequestException(
					"Hostname could not be resolved"
			);
		}

		for (InetAddress address : addresses) {

			if (isUnsafeAddress(address)) {
				throw new BadRequestException(
						"Hostname resolves to a private or restricted IP address"
				);
			}
		}

		return addresses;
	}
}
