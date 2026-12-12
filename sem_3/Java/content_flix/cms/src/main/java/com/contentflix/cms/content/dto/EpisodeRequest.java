package com.contentflix.cms.content.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import org.hibernate.validator.constraints.URL;

import com.contentflix.cms.content.entity.AudioEpisode;
import com.contentflix.cms.content.entity.VideoEpisode;

import io.swagger.v3.oas.annotations.media.Schema;

public record EpisodeRequest(
		@NotBlank @Size(max = 300) String title,
		@NotBlank @URL @Size(max = 2000) @Schema(example = "https://example.com/episode.mp4") String url,
		@NotNull @Positive Integer episodeNumber
) {

	public VideoEpisode toVideoEpisode() {
		return new VideoEpisode(title, url, episodeNumber);
	}

	public AudioEpisode toAudioEpisode() {
		return new AudioEpisode(title, url, episodeNumber);
	}

}
