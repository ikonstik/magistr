package com.contentflix.cms.unit.auth;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.Duration;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.redis.RedisConnectionFailureException;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.ValueOperations;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;

import com.contentflix.cms.config.AuthRateLimitFilter;
import com.contentflix.cms.config.AuthRateLimiter;

import jakarta.servlet.FilterChain;

@ExtendWith(MockitoExtension.class)
class AuthRateLimiterTest {

	@Mock
	private StringRedisTemplate redis;

	@Mock
	private ValueOperations<String, String> values;

	private AuthRateLimiter limiter;

	@BeforeEach
	void setUp() {
		when(redis.opsForValue()).thenReturn(values);
		limiter = new AuthRateLimiter(redis, 2, Duration.ofMinutes(1));
	}

	@Test
	void incrementsSharedCounterAndExpiresNewKey() {
		when(values.increment("auth:rate:203.0.113.8")).thenReturn(1L, 2L, 3L, 1L);

		assertTrue(limiter.allow("203.0.113.8"));
		assertTrue(limiter.allow("203.0.113.8"));
		assertFalse(limiter.allow("203.0.113.8"));
		assertTrue(limiter.allow("203.0.113.8"));

		verify(redis, times(2)).expire("auth:rate:203.0.113.8", Duration.ofMinutes(1));
	}

	@Test
	void allowsRequestWhenRedisIsDown() {
		when(values.increment("auth:rate:203.0.113.8")).thenThrow(new RedisConnectionFailureException("down"));

		assertTrue(limiter.allow("203.0.113.8"));

		verify(redis, never()).expire("auth:rate:203.0.113.8", Duration.ofMinutes(1));
	}

	@Test
	void doesNotExpireKeyThatAlreadyExists() {
		when(values.increment("auth:rate:203.0.113.8")).thenReturn(2L);

		assertTrue(limiter.allow("203.0.113.8"));

		verify(redis, never()).expire("auth:rate:203.0.113.8", Duration.ofMinutes(1));
	}

	@Test
	void filterReturnsTooManyRequests() throws Exception {
		when(values.increment("auth:rate:127.0.0.1")).thenReturn(1L, 2L);
		AuthRateLimiter oneRequest = new AuthRateLimiter(redis, 1, Duration.ofMinutes(1));
		AuthRateLimitFilter filter = new AuthRateLimitFilter(oneRequest);
		FilterChain chain = (request, response) -> {};

		MockHttpServletResponse first = new MockHttpServletResponse();
		filter.doFilter(loginRequest(), first, chain);
		MockHttpServletResponse second = new MockHttpServletResponse();
		filter.doFilter(loginRequest(), second, chain);

		assertEquals(200, first.getStatus());
		assertEquals(429, second.getStatus());
		assertEquals("{\"message\":\"Too many requests\"}", second.getContentAsString());
	}

	private MockHttpServletRequest loginRequest() {
		return new MockHttpServletRequest("POST", "/api/auth/login");
	}

}
