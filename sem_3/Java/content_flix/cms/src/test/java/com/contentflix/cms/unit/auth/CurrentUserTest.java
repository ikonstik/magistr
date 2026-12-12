package com.contentflix.cms.unit.auth;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;

import java.time.Instant;
import java.util.List;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;

import com.contentflix.cms.user.entity.UserAccount;
import com.contentflix.cms.user.service.CurrentUser;
import com.contentflix.cms.user.service.InvalidCredentialsException;

import jakarta.persistence.EntityManager;

@ExtendWith(MockitoExtension.class)
class CurrentUserTest {

	@Mock
	private EntityManager entityManager;

	@AfterEach
	void clearSecurityContext() {
		SecurityContextHolder.clearContext();
	}

	@Test
	void requireRejectsMissingAuthentication() {
		CurrentUser currentUser = new CurrentUser(entityManager);

		assertThrows(InvalidCredentialsException.class, currentUser::require);
	}

	@Test
	void requireUsesIdFromTokenWithoutLoadingUser() {
		UserAccount account = new UserAccount();
		when(entityManager.getReference(UserAccount.class, 7L)).thenReturn(account);
		SecurityContextHolder.getContext().setAuthentication(new JwtAuthenticationToken(jwt(7L), List.of()));
		CurrentUser currentUser = new CurrentUser(entityManager);

		assertSame(account, currentUser.require());
		assertEquals(7L, currentUser.id());
		assertEquals("anna", currentUser.username());
	}

	@Test
	void requireRejectsTokenWithoutUserId() {
		SecurityContextHolder.getContext().setAuthentication(new JwtAuthenticationToken(jwt(null), List.of()));
		CurrentUser currentUser = new CurrentUser(entityManager);

		assertThrows(InvalidCredentialsException.class, currentUser::require);
	}

	private Jwt jwt(Long userId) {
		Instant now = Instant.now();
		Jwt.Builder builder = Jwt.withTokenValue("token")
				.header("alg", "HS256")
				.subject("anna")
				.issuedAt(now)
				.expiresAt(now.plusSeconds(60));
		if (userId != null) {
			builder.claim("uid", userId);
		}
		return builder.build();
	}

}
