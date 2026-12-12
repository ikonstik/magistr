package com.contentflix.cms.user.service;

import org.springframework.security.oauth2.core.OAuth2Error;
import org.springframework.security.oauth2.core.OAuth2TokenValidator;
import org.springframework.security.oauth2.core.OAuth2TokenValidatorResult;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Component;

@Component
public class RevokedTokenValidator implements OAuth2TokenValidator<Jwt> {

	private final TokenRevocation revocation;

	public RevokedTokenValidator(TokenRevocation revocation) {
		this.revocation = revocation;
	}

	@Override
	public OAuth2TokenValidatorResult validate(Jwt token) {
		if (revocation.isRevoked(token.getId())) {
			return OAuth2TokenValidatorResult.failure(new OAuth2Error("invalid_token", "Token is revoked", null));
		}
		return OAuth2TokenValidatorResult.success();
	}

}
