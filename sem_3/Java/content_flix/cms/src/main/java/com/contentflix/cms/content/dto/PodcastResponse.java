package com.contentflix.cms.content.dto;

import com.contentflix.cms.content.entity.Podcast;

public record PodcastResponse(Long id, String title, String audioUrl, String author) {

	public static PodcastResponse from(Podcast podcast) {
		return new PodcastResponse(podcast.getId(), podcast.getTitle(), podcast.getAudioUrl(), podcast.getAuthor());
	}

}
