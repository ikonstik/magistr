package com.contentflix.cms.unit.auth;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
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

	private static final String KEY = "auth:rate:203.0.113.8";
	private static final Duration WINDOW = Duration.ofMinutes(1);

	@Mock
	private StringRedisTemplate redis;

	@Mock
	private ValueOperations<String, String> values;

	private AuthRateLimiter limiter;

	@BeforeEach
	void setUp() {
		when(redis.opsForValue()).thenReturn(values);
		limiter = new AuthRateLimiter(redis, 2, WINDOW);
	}

	@Test
	void createsCounterWithTtlInOneCommand() {
		when(values.setIfAbsent(KEY, "1", WINDOW)).thenReturn(true);

		assertTrue(limiter.allow("203.0.113.8"));

		verify(values).setIfAbsent(KEY, "1", WINDOW);
		verify(values, never()).increment(anyString());
		verify(redis, never()).expire(anyString(), any(Duration.class));
	}

	@Test
	void incrementsExistingCounterInsideTheSameWindow() {
		when(values.setIfAbsent(KEY, "1", WINDOW)).thenReturn(true, false, false, true);
		when(values.increment(KEY)).thenReturn(2L, 3L);

		assertTrue(limiter.allow("203.0.113.8"));
		assertTrue(limiter.allow("203.0.113.8"));
		assertFalse(limiter.allow("203.0.113.8"));
		assertTrue(limiter.allow("203.0.113.8"));

		verify(values, times(2)).increment(KEY);
		verify(redis, never()).expire(anyString(), any(Duration.class));
	}

	@Test
	void allowsRequestWhenRedisIsDown() {
		when(values.setIfAbsent(KEY, "1", WINDOW)).thenThrow(new RedisConnectionFailureException("down"));

		assertTrue(limiter.allow("203.0.113.8"));

		verify(values, never()).increment(anyString());
		verify(redis, never()).expire(anyString(), any(Duration.class));
	}

	@Test
	void filterReturnsTooManyRequests() throws Exception {
		when(values.setIfAbsent("auth:rate:127.0.0.1", "1", WINDOW)).thenReturn(true, false);
		when(values.increment("auth:rate:127.0.0.1")).thenReturn(2L);
		AuthRateLimiter oneRequest = new AuthRateLimiter(redis, 1, WINDOW);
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
