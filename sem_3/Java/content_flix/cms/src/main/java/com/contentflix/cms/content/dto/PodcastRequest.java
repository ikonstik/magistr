package com.contentflix.cms.content.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import org.hibernate.validator.constraints.URL;

import com.contentflix.cms.content.entity.Podcast;

import io.swagger.v3.oas.annotations.media.Schema;

public record PodcastRequest(
		@NotBlank @Size(max = 300) String title,
		@NotBlank @URL @Size(max = 2000) @Schema(example = "https://example.com/audio.mp3") String audioUrl,
		@NotBlank @Size(max = 200) String author
) {

	public Podcast toEntity() {
		return new Podcast(title, audioUrl, author);
	}

}
