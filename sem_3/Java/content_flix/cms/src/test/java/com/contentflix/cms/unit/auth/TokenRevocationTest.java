package com.contentflix.cms.unit.auth;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.Duration;
import java.time.Instant;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.redis.RedisConnectionFailureException;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.ValueOperations;

import com.contentflix.cms.user.service.TokenRevocation;

@ExtendWith(MockitoExtension.class)
class TokenRevocationTest {

	@Mock
	private StringRedisTemplate redis;

	@Mock
	private ValueOperations<String, String> values;

	private TokenRevocation revocation;

	@BeforeEach
	void setUp() {
		revocation = new TokenRevocation(redis);
	}

	@Test
	void detectsRevokedToken() {
		when(redis.hasKey("revoked:jti-1")).thenReturn(true);

		assertTrue(revocation.isRevoked("jti-1"));
	}

	@Test
	void acceptsTokenWhenRedisIsDown() {
		when(redis.hasKey("revoked:jti-1")).thenThrow(new RedisConnectionFailureException("down"));

		assertFalse(revocation.isRevoked("jti-1"));
	}

	@Test
	void storesRevocationUntilTokenExpires() {
		when(redis.opsForValue()).thenReturn(values);
		Instant expiresAt = Instant.now().plus(Duration.ofMinutes(30));

		revocation.revoke("jti-1", expiresAt);

		verify(values).set(org.mockito.ArgumentMatchers.eq("revoked:jti-1"), org.mockito.ArgumentMatchers.eq("1"), org.mockito.ArgumentMatchers.any(Duration.class));
	}

	@Test
	void keepsLogoutSuccessfulWhenRedisIsDown() {
		when(redis.opsForValue()).thenReturn(values);
		doThrow(new RedisConnectionFailureException("down"))
				.when(values).set(org.mockito.ArgumentMatchers.anyString(), org.mockito.ArgumentMatchers.anyString(), org.mockito.ArgumentMatchers.any(Duration.class));

		revocation.revoke("jti-1", Instant.now().plusSeconds(60));
	}

}
