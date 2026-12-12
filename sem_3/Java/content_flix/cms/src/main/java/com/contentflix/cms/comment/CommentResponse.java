package com.contentflix.cms.comment;

import java.time.Instant;
import java.util.List;
import java.util.Map;

public record CommentResponse(
		String id,
		Long contentId,
		ContentType contentType,
		Long authorId,
		String authorUsername,
		String text,
		Instant createdAt,
		List<ReplyResponse> replies,
		Map<String, Object> metadata
) {

	public static CommentResponse from(Comment comment) {
		List<Reply> stored = comment.getReplies() == null ? List.of() : comment.getReplies();
		return new CommentResponse(
				comment.getId(),
				comment.getContentId(),
				comment.getContentType(),
				comment.getAuthorId(),
				comment.getAuthorUsername(),
				comment.getText(),
				comment.getCreatedAt(),
				stored.stream().map(ReplyResponse::from).toList(),
				comment.getMetadata() == null ? Map.of() : comment.getMetadata());
	}

}
