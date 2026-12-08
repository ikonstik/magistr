package com.contentflix.cms.user.service;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.contentflix.cms.user.RevokedToken;
import com.contentflix.cms.user.RevokedTokenRepository;
import com.contentflix.cms.user.dto.LoginRequest;
import com.contentflix.cms.user.dto.LoginResponse;
import com.contentflix.cms.user.dto.RegisterRequest;
import com.contentflix.cms.user.dto.UserResponse;
import com.contentflix.cms.user.entity.Role;
import com.contentflix.cms.user.entity.UserAccount;
import com.contentflix.cms.user.repos.UserRepository;

@Service
public class AuthService {

	private final UserRepository users;
	private final PasswordEncoder passwordEncoder;
	private final JwtService jwtService;
	private final RevokedTokenRepository revokedTokens;

	public AuthService(
			UserRepository users,
			PasswordEncoder passwordEncoder,
			JwtService jwtService,
			RevokedTokenRepository revokedTokens) {
		this.users = users;
		this.passwordEncoder = passwordEncoder;
		this.jwtService = jwtService;
		this.revokedTokens = revokedTokens;
	}

	@Transactional
	public UserResponse register(RegisterRequest request) {
		if (users.existsByUsername(request.username())) {
			throw new RegistrationConflictException("Username is already taken");
		}
		if (users.existsByEmail(request.email())) {
			throw new RegistrationConflictException("Email is already taken");
		}
		UserAccount user = new UserAccount();
		user.setUsername(request.username());
		user.setEmail(request.email());
		user.setPassword(passwordEncoder.encode(request.password()));
		user.setRole(Role.USER);
		return UserResponse.from(users.save(user));
	}

	public LoginResponse login(LoginRequest request) {
		UserAccount user = users.findByUsername(request.username())
				.filter(found -> passwordEncoder.matches(request.password(), found.getPassword()))
				.orElseThrow(() -> new InvalidCredentialsException("Invalid username or password"));
		return new LoginResponse(jwtService.createToken(user), user.getUsername(), user.getRole());
	}

	public void logout(Jwt token) {
		String tokenId = token.getId();
		if (tokenId == null || revokedTokens.existsById(tokenId)) {
			return;
		}
		RevokedToken revokedToken = new RevokedToken();
		revokedToken.setId(tokenId);
		revokedToken.setExpiresAt(token.getExpiresAt());
		revokedTokens.save(revokedToken);
	}

}
