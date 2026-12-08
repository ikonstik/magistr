package com.contentflix.cms.unit.auth;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.when;

import java.time.Instant;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.oauth2.jwt.Jwt;

import com.contentflix.cms.user.RevokedTokenRepository;
import com.contentflix.cms.user.service.RevokedTokenValidator;

@ExtendWith(MockitoExtension.class)
class RevokedTokenValidatorTest {

	@Mock
	private RevokedTokenRepository revokedTokens;

	@Test
	void acceptsTokenThatIsNotRevoked() {
		when(revokedTokens.existsById("jti-1")).thenReturn(false);
		RevokedTokenValidator validator = new RevokedTokenValidator(revokedTokens);

		assertFalse(validator.validate(jwt("jti-1")).hasErrors());
	}

	@Test
	void rejectsRevokedToken() {
		when(revokedTokens.existsById("jti-1")).thenReturn(true);
		RevokedTokenValidator validator = new RevokedTokenValidator(revokedTokens);

		assertTrue(validator.validate(jwt("jti-1")).hasErrors());
	}

	private Jwt jwt(String id) {
		Instant now = Instant.now();
		return Jwt.withTokenValue("token")
				.header("alg", "HS256")
				.subject("anna")
				.issuedAt(now)
				.expiresAt(now.plusSeconds(60))
				.jti(id)
				.build();
	}

}
