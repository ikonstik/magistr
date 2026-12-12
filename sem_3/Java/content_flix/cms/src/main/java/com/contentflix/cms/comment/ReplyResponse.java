package com.contentflix.cms.comment;

import java.time.Instant;

public record ReplyResponse(
		String id,
		String commentId,
		Long authorId,
		String authorUsername,
		String text,
		Instant createdAt
) {

	public static ReplyResponse from(Reply reply) {
		return new ReplyResponse(
				reply.getId(),
				reply.getCommentId(),
				reply.getAuthorId(),
				reply.getAuthorUsername(),
				reply.getText(),
				reply.getCreatedAt());
	}

}
