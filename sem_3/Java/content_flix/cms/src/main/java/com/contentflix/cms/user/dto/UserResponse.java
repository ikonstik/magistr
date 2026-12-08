package com.contentflix.cms.user.dto;

import com.contentflix.cms.user.entity.Role;
import com.contentflix.cms.user.entity.UserAccount;

public record UserResponse(Long id, String username, String email, Role role) {

	public static UserResponse from(UserAccount user) {
		return new UserResponse(user.getId(), user.getUsername(), user.getEmail(), user.getRole());
	}

}
