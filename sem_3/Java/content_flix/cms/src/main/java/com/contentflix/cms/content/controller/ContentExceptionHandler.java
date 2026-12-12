package com.contentflix.cms.content.controller;

import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import com.contentflix.cms.comment.InvalidCommentMetadataException;
import com.contentflix.cms.common.InvalidPageRequestException;
import com.contentflix.cms.content.service.ContentAccessDeniedException;
import com.contentflix.cms.content.service.ContentNotFoundException;

@RestControllerAdvice
public class ContentExceptionHandler {

	@ExceptionHandler(ContentNotFoundException.class)
	public ResponseEntity<Map<String, String>> notFound(ContentNotFoundException exception) {
		return ResponseEntity.status(HttpStatus.NOT_FOUND)
				.body(Map.of("message", exception.getMessage()));
	}

	@ExceptionHandler(ContentAccessDeniedException.class)
	public ResponseEntity<Map<String, String>> forbidden(ContentAccessDeniedException exception) {
		return ResponseEntity.status(HttpStatus.FORBIDDEN)
				.body(Map.of("message", exception.getMessage()));
	}

	@ExceptionHandler(InvalidPageRequestException.class)
	public ResponseEntity<Map<String, String>> invalidPage(InvalidPageRequestException exception) {
		return ResponseEntity.badRequest().body(Map.of("message", exception.getMessage()));
	}

	@ExceptionHandler(InvalidCommentMetadataException.class)
	public ResponseEntity<Map<String, String>> invalidMetadata(InvalidCommentMetadataException exception) {
		return ResponseEntity.badRequest().body(Map.of("message", exception.getMessage()));
	}

	@ExceptionHandler(MethodArgumentNotValidException.class)
	public ResponseEntity<Map<String, String>> invalid(MethodArgumentNotValidException exception) {
		String message = exception.getBindingResult().getFieldErrors().stream()
				.map(error -> error.getField() + ": " + error.getDefaultMessage())
				.collect(Collectors.joining(", "));
		return ResponseEntity.badRequest().body(Map.of("message", message));
	}

}
