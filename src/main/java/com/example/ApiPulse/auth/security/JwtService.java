package com.example.ApiPulse.auth.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.util.Date;
import java.util.function.Function;

@Service
public class JwtService {

	private final SecretKey secretKey;
	private final long jwtExpiration;

	public  JwtService (
		@Value("${jwt.secret}") String secret,
		@Value("${jwt.expiration}") long jwtExpiration) {

		this.secretKey = Keys.hmacShaKeyFor(
				Decoders.BASE64.decode(secret)
		);
		this.jwtExpiration = jwtExpiration;
	}

	public String generateToken(UserDetails userDetails){
		return Jwts.builder()
				.subject(userDetails.getUsername())
				.issuedAt(new Date())
				.expiration(
						new Date(System.currentTimeMillis() + jwtExpiration)
				)
				.signWith(secretKey)
				.compact();
	}


	public String extractUsername(String token){
		return extractClaim(
				token, Claims::getSubject
		);
	}

	public Date extractExpiration(String token){
		return extractClaim(
				token, Claims::getExpiration
		);
	}

	public <T> T extractClaim(
			String token,
			Function<Claims, T> claimsResolver) {

		Claims claims = extractAllClaims(token);

		return claimsResolver.apply(claims);
	}


	private Claims extractAllClaims(String token) {

		return Jwts.parser()
				.verifyWith(secretKey)
				.build()
				.parseSignedClaims(token)
				.getPayload();
	}


	public boolean isTokenValid(
			String token,
			UserDetails userDetails) {

		final String username = extractUsername(token);

		return username.equals(userDetails.getUsername())
				&& !isTokenExpired(token);
	}


	private boolean isTokenExpired(String token) {

		return extractExpiration(token)
				.before(new Date());
	}

	public long getJwtExpiration() {
		return jwtExpiration;
	}

}
