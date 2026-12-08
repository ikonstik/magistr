package com.contentflix.cms.unit.auth;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.Instant;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jwt.Jwt;

import com.contentflix.cms.user.RevokedToken;
import com.contentflix.cms.user.RevokedTokenRepository;
import com.contentflix.cms.user.dto.LoginRequest;
import com.contentflix.cms.user.dto.RegisterRequest;
import com.contentflix.cms.user.entity.Role;
import com.contentflix.cms.user.entity.UserAccount;
import com.contentflix.cms.user.repos.UserRepository;
import com.contentflix.cms.user.service.AuthService;
import com.contentflix.cms.user.service.InvalidCredentialsException;
import com.contentflix.cms.user.service.JwtService;
import com.contentflix.cms.user.service.RegistrationConflictException;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

	@Mock
	private UserRepository users;

	@Mock
	private PasswordEncoder passwordEncoder;

	@Mock
	private JwtService jwtService;

	@Mock
	private RevokedTokenRepository revokedTokens;

	private AuthService authService;

	@BeforeEach
	void setUp() {
		authService = new AuthService(users, passwordEncoder, jwtService, revokedTokens);
	}

	@Test
	void registerRejectsTakenUsername() {
		when(users.existsByUsername("anna")).thenReturn(true);

		assertThrows(RegistrationConflictException.class, () -> authService.register(request("anna", "anna@example.com")));
		verify(users, never()).save(any());
	}

	@Test
	void registerRejectsTakenEmail() {
		when(users.existsByUsername("anna")).thenReturn(false);
		when(users.existsByEmail("anna@example.com")).thenReturn(true);

		assertThrows(RegistrationConflictException.class, () -> authService.register(request("anna", "anna@example.com")));
		verify(users, never()).save(any());
	}

	@Test
	void registerSavesUserWithUserRole() {
		when(users.existsByUsername("anna")).thenReturn(false);
		when(users.existsByEmail("anna@example.com")).thenReturn(false);
		when(passwordEncoder.encode("password1")).thenReturn("hash");
		when(users.save(any())).thenAnswer(invocation -> invocation.getArgument(0));

		var response = authService.register(request("anna", "anna@example.com"));

		assertEquals("anna", response.username());
		assertEquals(Role.USER, response.role());
	}

	@Test
	void loginRejectsWrongPassword() {
		UserAccount user = account("anna", "hash");
		when(users.findByUsername("anna")).thenReturn(Optional.of(user));
		when(passwordEncoder.matches("wrong-pass", "hash")).thenReturn(false);

		assertThrows(InvalidCredentialsException.class,
				() -> authService.login(new LoginRequest("anna", "wrong-pass")));
	}

	@Test
	void loginReturnsTokenForMatchingPassword() {
		UserAccount user = account("anna", "hash");
		when(users.findByUsername("anna")).thenReturn(Optional.of(user));
		when(passwordEncoder.matches("password1", "hash")).thenReturn(true);
		when(jwtService.createToken(user)).thenReturn("token");

		var response = authService.login(new LoginRequest("anna", "password1"));

		assertEquals("token", response.token());
		assertEquals("anna", response.username());
		assertEquals(Role.USER, response.role());
	}

	@Test
	void logoutStoresTokenId() {
		Jwt token = jwt("jti-1");
		when(revokedTokens.existsById("jti-1")).thenReturn(false);

		authService.logout(token);

		ArgumentCaptor<RevokedToken> saved = ArgumentCaptor.forClass(RevokedToken.class);
		verify(revokedTokens).save(saved.capture());
		assertEquals("jti-1", saved.getValue().getId());
	}

	@Test
	void logoutSkipsTokenThatIsAlreadyRevoked() {
		when(revokedTokens.existsById("jti-1")).thenReturn(true);

		authService.logout(jwt("jti-1"));

		verify(revokedTokens, never()).save(any());
	}

	private RegisterRequest request(String username, String email) {
		return new RegisterRequest(username, email, "password1");
	}

	private UserAccount account(String username, String password) {
		UserAccount user = new UserAccount();
		user.setUsername(username);
		user.setPassword(password);
		user.setRole(Role.USER);
		return user;
	}

	private Jwt jwt(String id) {
		Instant now = Instant.now();
		return Jwt.withTokenValue("token")
				.header("alg", "HS256")
				.subject("anna")
				.issuedAt(now)
				.expiresAt(now.plusSeconds(60))
				.jti(id)
				.build();
	}

}
