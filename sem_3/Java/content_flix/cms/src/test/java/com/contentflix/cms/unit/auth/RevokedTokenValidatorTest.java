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

import com.contentflix.cms.user.service.RevokedTokenValidator;
import com.contentflix.cms.user.service.TokenRevocation;

@ExtendWith(MockitoExtension.class)
class RevokedTokenValidatorTest {

	@Mock
	private TokenRevocation revocation;

	@Test
	void acceptsTokenThatIsNotRevoked() {
		when(revocation.isRevoked("jti-1")).thenReturn(false);
		RevokedTokenValidator validator = new RevokedTokenValidator(revocation);

		assertFalse(validator.validate(jwt("jti-1")).hasErrors());
	}

	@Test
	void rejectsRevokedToken() {
		when(revocation.isRevoked("jti-1")).thenReturn(true);
		RevokedTokenValidator validator = new RevokedTokenValidator(revocation);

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
