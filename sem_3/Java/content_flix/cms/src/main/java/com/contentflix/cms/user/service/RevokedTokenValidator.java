package com.contentflix.cms.user.service;

import org.springframework.security.oauth2.core.OAuth2Error;
import org.springframework.security.oauth2.core.OAuth2TokenValidator;
import org.springframework.security.oauth2.core.OAuth2TokenValidatorResult;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Component;

import com.contentflix.cms.user.RevokedTokenRepository;

@Component
public class RevokedTokenValidator implements OAuth2TokenValidator<Jwt> {

	private final RevokedTokenRepository revokedTokens;

	public RevokedTokenValidator(RevokedTokenRepository revokedTokens) {
		this.revokedTokens = revokedTokens;
	}

	@Override
	public OAuth2TokenValidatorResult validate(Jwt token) {
		String tokenId = token.getId();
		if (tokenId != null && revokedTokens.existsById(tokenId)) {
			return OAuth2TokenValidatorResult.failure(new OAuth2Error("invalid_token", "Token is revoked", null));
		}
		return OAuth2TokenValidatorResult.success();
	}

}
