package com.contentflix.cms.config;

import java.time.Clock;
import java.time.Duration;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.concurrent.ConcurrentHashMap;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class AuthRateLimiter {

	private final int limit;
	private final Duration window;
	private final Clock clock;
	private final ConcurrentHashMap<String, Deque<Long>> hits = new ConcurrentHashMap<>();

	@Autowired
	public AuthRateLimiter(
			@Value("${cms.auth.rate-limit.requests}") int limit,
			@Value("${cms.auth.rate-limit.window}") Duration window) {
		this(limit, window, Clock.systemUTC());
	}

	public AuthRateLimiter(int limit, Duration window, Clock clock) {
		this.limit = limit;
		this.window = window;
		this.clock = clock;
	}

	public boolean allow(String key) {
		long now = clock.millis();
		long cutoff = now - window.toMillis();
		Deque<Long> attempts = hits.computeIfAbsent(key, ignored -> new ArrayDeque<>());
		synchronized (attempts) {
			while (!attempts.isEmpty() && attempts.peekFirst() <= cutoff) {
				attempts.removeFirst();
			}
			if (attempts.size() >= limit) {
				return false;
			}
			attempts.addLast(now);
			return true;
		}
	}

}
