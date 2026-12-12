package com.contentflix.cms.user.service;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Component;

import com.contentflix.cms.user.entity.UserAccount;

import jakarta.persistence.EntityManager;

@Component
public class CurrentUser {

	private final EntityManager entityManager;

	public CurrentUser(EntityManager entityManager) {
		this.entityManager = entityManager;
	}

	public UserAccount require() {
		return entityManager.getReference(UserAccount.class, id());
	}

	public Long id() {
		Object raw = jwt().getClaim("uid");
		if (!(raw instanceof Number number)) {
			throw new InvalidCredentialsException("Unauthorized");
		}
		return number.longValue();
	}

	public String username() {
		String subject = jwt().getSubject();
		if (subject == null || subject.isBlank()) {
			throw new InvalidCredentialsException("Unauthorized");
		}
		return subject;
	}

	private Jwt jwt() {
		Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
		if (authentication == null || !authentication.isAuthenticated() || !(authentication.getPrincipal() instanceof Jwt jwt)) {
			throw new InvalidCredentialsException("Unauthorized");
		}
		return jwt;
	}

}
