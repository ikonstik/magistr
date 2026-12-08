package com.contentflix.cms.user.dto;

import com.contentflix.cms.user.entity.Role;

public record LoginResponse(String token, String username, Role role) {
}
