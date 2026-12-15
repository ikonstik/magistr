package com.contentflix.cms.config;

import java.time.Duration;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.dao.DataAccessException;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

@Component
public class AuthRateLimiter {

	static final String KEY_PREFIX = "auth:rate:";

	private static final Logger log = LoggerFactory.getLogger(AuthRateLimiter.class);

	private final StringRedisTemplate redis;
	private final int limit;
	private final Duration window;

	public AuthRateLimiter(
			StringRedisTemplate redis,
			@Value("${cms.auth.rate-limit.requests}") int limit,
			@Value("${cms.auth.rate-limit.window}") Duration window) {
		this.redis = redis;
		this.limit = limit;
		this.window = window;
	}

	public boolean allow(String key) {
		String redisKey = KEY_PREFIX + key;
		try {
			Boolean created = redis.opsForValue().setIfAbsent(redisKey, "1", window);
			if (Boolean.TRUE.equals(created)) {
				return 1L <= limit;
			}
			Long count = redis.opsForValue().increment(redisKey);
			return count != null && count <= limit;
		} catch (DataAccessException exception) {
			log.warn("Redis is unavailable, auth rate limit skipped");
			return true;
		}
	}

}
