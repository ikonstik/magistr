package com.contentflix.cms.content.service;

public class ContentAccessDeniedException extends RuntimeException {

	public ContentAccessDeniedException(String message) {
		super(message);
	}

}
