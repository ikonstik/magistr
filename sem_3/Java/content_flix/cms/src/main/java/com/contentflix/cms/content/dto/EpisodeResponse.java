package com.contentflix.cms.content.dto;

import com.contentflix.cms.content.entity.Episode;

public record EpisodeResponse(Long id, String title, String url, Integer episodeNumber) {

	public static EpisodeResponse from(Episode episode) {
		return new EpisodeResponse(episode.getId(), episode.getTitle(), episode.getUrl(), episode.getEpisodeNumber());
	}

}
