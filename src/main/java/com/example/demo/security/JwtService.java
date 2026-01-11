package com.example.demo.security;

import java.security.Key;
import java.util.List;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import jakarta.annotation.PostConstruct;

@Service
public class JwtService {

	@Value("${jwt.secret}")
	private String secret;

	@Value("${jwt.expiration-ms}")
	private long expirationMs;

	private Key key;

	@PostConstruct
	public void init() {
		this.key = Keys.hmacShaKeyFor(secret.getBytes());
	}

//	public String generateToken(String username) {
//		Date now = new Date();
//		Date expiry = new Date(now.getTime() + expirationMs);
//
//		return Jwts.builder().setSubject(username).
//	    setIssuedAt(now).
//   	setExpiration(expiry)
//				.signWith(key, SignatureAlgorithm.HS256).compact();
//	}
	
	public String generateToken(String username, String role) {
	    return Jwts.builder()
	            .setSubject(username)
	            .claim("roles", List.of(role))   // ✅ include roles
	            .signWith(key, SignatureAlgorithm.HS256)
	            .compact();
	}

	public String extractUsername(String token) {
		return Jwts.parserBuilder().setSigningKey(key).build().parseClaimsJws(token).getBody().getSubject();
	}
}
