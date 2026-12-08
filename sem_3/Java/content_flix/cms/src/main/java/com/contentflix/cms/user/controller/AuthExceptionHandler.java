package com.contentflix.cms.user.controller;

import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import com.contentflix.cms.user.service.InvalidCredentialsException;
import com.contentflix.cms.user.service.RegistrationConflictException;

@RestControllerAdvice
public class AuthExceptionHandler {

	@ExceptionHandler(RegistrationConflictException.class)
	public ResponseEntity<Map<String, String>> conflict(RegistrationConflictException exception) {
		return ResponseEntity.status(HttpStatus.CONFLICT)
				.body(Map.of("message", exception.getMessage()));
	}

	@ExceptionHandler(InvalidCredentialsException.class)
	public ResponseEntity<Map<String, String>> unauthorized(InvalidCredentialsException exception) {
		return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
				.body(Map.of("message", exception.getMessage()));
	}

}
