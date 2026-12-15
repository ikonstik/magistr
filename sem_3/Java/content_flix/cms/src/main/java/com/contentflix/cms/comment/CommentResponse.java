package com.contentflix.cms.comment;

import java.time.Instant;
import java.util.Map;

public record CommentResponse(
		String id,
		Long contentId,
		ContentType contentType,
		Long authorId,
		String authorUsername,
		String text,
		Instant createdAt,
		Map<String, Object> metadata
) {

	public static CommentResponse from(Comment comment) {
		return new CommentResponse(
				comment.getId(),
				comment.getContentId(),
				comment.getContentType(),
				comment.getAuthorId(),
				comment.getAuthorUsername(),
				comment.getText(),
				comment.getCreatedAt(),
				comment.getMetadata() == null ? Map.of() : comment.getMetadata());
	}

}
