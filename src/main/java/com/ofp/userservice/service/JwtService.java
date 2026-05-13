package com.ofp.userservice.service;

import java.security.Key;
import java.util.Base64;
import java.util.Date;

import org.springframework.stereotype.Service;

import com.ofp.userservice.config.JwtProperties;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class JwtService {

	private final JwtProperties jwtProperties;

	private Key getSigningKey() {
		byte[] keyBytes = Base64.getDecoder().decode(jwtProperties.getSecret());
		return Keys.hmacShaKeyFor(keyBytes);
	}


    public String generateToken(String username, String role) {
        return Jwts.builder()
                .setSubject(username)
                .claim("role", role)
                .setIssuedAt(new Date())
                .setExpiration(new Date(System.currentTimeMillis() + jwtProperties.getExpiration()))
                .signWith(getSigningKey(), SignatureAlgorithm.HS256)
                .compact();
    }


    public String extractRole(String token) {
    	return getClaims(token).get("role", String.class);
    }


    public boolean isTokenValid(String token) {
    	try {
    		getClaims(token);
    		return true;
    	} catch (Exception e) {
    		return false;
    	}
    }


    private Claims getClaims(String token) {
    	return Jwts.parserBuilder()
    			.setSigningKey(getSigningKey())
    			.build()
    			.parseClaimsJws(token)
    			.getBody();
    }

}
