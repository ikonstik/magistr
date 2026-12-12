package com.contentflix.cms.unit.auth;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import java.nio.charset.StandardCharsets;
import java.time.Duration;

import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;

import org.junit.jupiter.api.Test;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;

import com.contentflix.cms.user.entity.Role;
import com.contentflix.cms.user.entity.UserAccount;
import com.contentflix.cms.user.service.JwtService;
import com.nimbusds.jose.jwk.source.ImmutableSecret;

class JwtServiceTest {

	@Test
	void createTokenContainsUserRoleAndId() {
		String secret = "my_super_strongest_secret_key32b";
		SecretKey key = new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), "HmacSHA256");
		JwtEncoder encoder = new NimbusJwtEncoder(new ImmutableSecret<>(key));
		JwtService jwtService = new JwtService(encoder, Duration.ofHours(2));
		UserAccount user = new UserAccount();
		user.setId(7L);
		user.setUsername("anna");
		user.setRole(Role.USER);

		String token = jwtService.createToken(user);
		Jwt jwt = NimbusJwtDecoder.withSecretKey(key).build().decode(token);

		assertEquals("anna", jwt.getSubject());
		assertEquals(7L, ((Number) jwt.getClaim("uid")).longValue());
		assertEquals("USER", jwt.getClaimAsString("role"));
		assertNotNull(jwt.getId());
		assertNotNull(jwt.getExpiresAt());
	}

}
