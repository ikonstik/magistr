package com.contentflix.cms.user.service;

import java.time.Duration;
import java.time.Instant;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataAccessException;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

@Component
public class TokenRevocation {

	static final String KEY_PREFIX = "revoked:";

	private static final Logger log = LoggerFactory.getLogger(TokenRevocation.class);

	private final StringRedisTemplate redis;

	public TokenRevocation(StringRedisTemplate redis) {
		this.redis = redis;
	}

	public boolean isRevoked(String tokenId) {
		if (tokenId == null) {
			return false;
		}
		try {
			return Boolean.TRUE.equals(redis.hasKey(KEY_PREFIX + tokenId));
		} catch (DataAccessException exception) {
			log.warn("Redis is unavailable, token revocation check skipped");
			return false;
		}
	}

	public void revoke(String tokenId, Instant expiresAt) {
		if (tokenId == null || expiresAt == null) {
			return;
		}
		Duration ttl = Duration.between(Instant.now(), expiresAt);
		if (ttl.isZero() || ttl.isNegative()) {
			return;
		}
		try {
			redis.opsForValue().set(KEY_PREFIX + tokenId, "1", ttl);
		} catch (DataAccessException exception) {
			log.warn("Redis is unavailable, token revocation was not stored");
		}
	}

}
