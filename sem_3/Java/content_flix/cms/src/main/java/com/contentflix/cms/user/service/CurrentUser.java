package com.contentflix.cms.user.service;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

import com.contentflix.cms.user.entity.UserAccount;
import com.contentflix.cms.user.repos.UserRepository;

@Component
public class CurrentUser {

	private final UserRepository users;

	public CurrentUser(UserRepository users) {
		this.users = users;
	}

	public UserAccount require() {
		Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
		if (authentication == null || !authentication.isAuthenticated()) {
			throw new InvalidCredentialsException("Unauthorized");
		}
		return users.findByUsername(authentication.getName())
				.orElseThrow(() -> new InvalidCredentialsException("Unauthorized"));
	}

}
