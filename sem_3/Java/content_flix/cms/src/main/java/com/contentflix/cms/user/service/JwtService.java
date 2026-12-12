package com.contentflix.cms.user.service;

import java.time.Duration;
import java.time.Instant;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.stereotype.Service;

import com.contentflix.cms.user.entity.UserAccount;

@Service
public class JwtService {

	private final JwtEncoder jwtEncoder;
	private final Duration expiration;

	public JwtService(JwtEncoder jwtEncoder, @Value("${cms.jwt.expiration}") Duration expiration) {
		this.jwtEncoder = jwtEncoder;
		this.expiration = expiration;
	}

	public String createToken(UserAccount user) {
		Instant now = Instant.now();
		if (user.getId() == null) {
			throw new IllegalStateException("User id is required");
		}
		JwtClaimsSet claims = JwtClaimsSet.builder()
				.id(UUID.randomUUID().toString())
				.subject(user.getUsername())
				.issuedAt(now)
				.expiresAt(now.plus(expiration))
				.claim("uid", user.getId())
				.claim("role", user.getRole().name())
				.build();
		JwsHeader header = JwsHeader.with(MacAlgorithm.HS256).build();
		return jwtEncoder.encode(JwtEncoderParameters.from(header, claims)).getTokenValue();
	}

}
