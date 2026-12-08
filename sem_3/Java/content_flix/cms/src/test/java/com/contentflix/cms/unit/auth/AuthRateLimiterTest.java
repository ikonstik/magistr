package com.contentflix.cms.unit.auth;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneId;

import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;

import com.contentflix.cms.config.AuthRateLimitFilter;
import com.contentflix.cms.config.AuthRateLimiter;

import jakarta.servlet.FilterChain;

class AuthRateLimiterTest {

	@Test
	void blocksCallsInsideTheWindowAndAllowsThemAfterIt() {
		AdjustableClock clock = new AdjustableClock(Instant.parse("2026-12-01T00:00:00Z"));
		AuthRateLimiter limiter = new AuthRateLimiter(2, Duration.ofMinutes(1), clock);

		assertTrue(limiter.allow("127.0.0.1"));
		assertTrue(limiter.allow("127.0.0.1"));
		assertFalse(limiter.allow("127.0.0.1"));

		clock.advance(Duration.ofMinutes(1));

		assertTrue(limiter.allow("127.0.0.1"));
	}

	@Test
	void filterReturnsTooManyRequests() throws Exception {
		AuthRateLimiter limiter = new AuthRateLimiter(1, Duration.ofMinutes(1), Clock.systemUTC());
		AuthRateLimitFilter filter = new AuthRateLimitFilter(limiter);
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

	private static final class AdjustableClock extends Clock {

		private Instant now;

		private AdjustableClock(Instant now) {
			this.now = now;
		}

		private void advance(Duration duration) {
			now = now.plus(duration);
		}

		@Override
		public ZoneId getZone() {
			return ZoneId.of("UTC");
		}

		@Override
		public Clock withZone(ZoneId zone) {
			return this;
		}

		@Override
		public Instant instant() {
			return now;
		}

	}

}
