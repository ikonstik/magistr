package com.contentflix.cms.content.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import org.hibernate.validator.constraints.URL;

import com.contentflix.cms.content.entity.Video;

import io.swagger.v3.oas.annotations.media.Schema;

public record VideoRequest(
		@NotBlank @Size(max = 300) String title,
		@NotBlank @URL @Size(max = 2000) @Schema(example = "https://example.com/video.mp4") String url,
		@NotNull @Positive @Schema(example = "120") Integer durationSeconds,
		@NotBlank @Size(max = 200) String author
) {

	public Video toEntity() {
		return new Video(title, url, durationSeconds, author);
	}

}
