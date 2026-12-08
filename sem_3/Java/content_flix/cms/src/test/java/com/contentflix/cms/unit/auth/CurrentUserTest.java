package com.contentflix.cms.unit.auth;

import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;

import com.contentflix.cms.user.entity.UserAccount;
import com.contentflix.cms.user.repos.UserRepository;
import com.contentflix.cms.user.service.CurrentUser;
import com.contentflix.cms.user.service.InvalidCredentialsException;

@ExtendWith(MockitoExtension.class)
class CurrentUserTest {

	@Mock
	private UserRepository users;

	@AfterEach
	void clearSecurityContext() {
		SecurityContextHolder.clearContext();
	}

	@Test
	void requireRejectsMissingAuthentication() {
		CurrentUser currentUser = new CurrentUser(users);

		assertThrows(InvalidCredentialsException.class, currentUser::require);
	}

	@Test
	void requireReturnsStoredAccount() {
		UserAccount account = new UserAccount();
		account.setUsername("anna");
		when(users.findByUsername("anna")).thenReturn(Optional.of(account));
		SecurityContextHolder.getContext().setAuthentication(
				new UsernamePasswordAuthenticationToken("anna", "password", List.of()));
		CurrentUser currentUser = new CurrentUser(users);

		assertSame(account, currentUser.require());
	}

	@Test
	void requireRejectsUnknownUsername() {
		when(users.findByUsername("anna")).thenReturn(Optional.empty());
		SecurityContextHolder.getContext().setAuthentication(
				new UsernamePasswordAuthenticationToken("anna", "password", List.of()));
		CurrentUser currentUser = new CurrentUser(users);

		assertThrows(InvalidCredentialsException.class, currentUser::require);
	}

}
