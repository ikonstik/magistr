package com.contentflix.cms.comment;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.regex.Pattern;

public final class CommentMetadata {

	public static final int MAX_ENTRIES = 8;
	public static final int MAX_TEXT = 200;
	private static final int MAX_NUMBER_LENGTH = 32;
	private static final Pattern KEY = Pattern.compile("[A-Za-z][A-Za-z0-9_]{0,31}");

	private CommentMetadata() {
	}

	public static String error(Map<String, Object> metadata) {
		if (metadata == null || metadata.isEmpty()) {
			return null;
		}
		if (metadata.size() > MAX_ENTRIES) {
			return "at most " + MAX_ENTRIES + " entries";
		}
		for (Map.Entry<String, Object> entry : metadata.entrySet()) {
			if (entry.getKey() == null || !KEY.matcher(entry.getKey()).matches()) {
				return "key must start with a letter and contain only letters, digits, and underscores, up to 32 characters";
			}
			String valueError = valueError(entry.getValue());
			if (valueError != null) {
				return valueError;
			}
		}
		return null;
	}

	public static Map<String, Object> copy(Map<String, Object> metadata) {
		String error = error(metadata);
		if (error != null) {
			throw new InvalidCommentMetadataException("metadata: " + error);
		}
		if (metadata == null || metadata.isEmpty()) {
			return new LinkedHashMap<>();
		}
		return new LinkedHashMap<>(metadata);
	}

	private static String valueError(Object value) {
		if (value instanceof String text) {
			if (text.length() > MAX_TEXT) {
				return "text value is longer than " + MAX_TEXT + " characters";
			}
			return null;
		}
		if (value instanceof Boolean) {
			return null;
		}
		if (value instanceof Number number) {
			if (number instanceof Double d && !Double.isFinite(d)) {
				return "value must be text, number, or boolean";
			}
			if (number instanceof Float f && !Float.isFinite(f)) {
				return "value must be text, number, or boolean";
			}
			if (number.toString().length() > MAX_NUMBER_LENGTH) {
				return "number is too long";
			}
			return null;
		}
		return "value must be text, number, or boolean";
	}

}
