package com.contentflix.cms.content.service;

public class ContentNotFoundException extends RuntimeException {

	public ContentNotFoundException(String message) {
		super(message);
	}

}
