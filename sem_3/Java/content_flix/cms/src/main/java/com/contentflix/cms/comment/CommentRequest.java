package com.contentflix.cms.comment;

import java.util.Map;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record CommentRequest(
		@NotNull Long contentId,
		@NotNull ContentType contentType,
		@NotBlank @Size(max = 2000) String text,
		@ValidCommentMetadata Map<String, Object> metadata
) {
}
