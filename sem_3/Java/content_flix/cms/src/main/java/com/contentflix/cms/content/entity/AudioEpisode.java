package com.contentflix.cms.content.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

import com.fasterxml.jackson.annotation.JsonIgnore;

@Entity
@Table(
		name = "audio_episodes",
		uniqueConstraints = @UniqueConstraint(columnNames = {"podcast_id", "episode_number"})
)
public class AudioEpisode extends Episode {

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "podcast_id", nullable = false)
	private Podcast podcast;

	public AudioEpisode() {
	}

	public AudioEpisode(String title, String url, Integer episodeNumber) {
		super(title, url, episodeNumber);
	}

	void attachTo(Podcast podcast) {
		this.podcast = podcast;
	}

	void detach() {
		this.podcast = null;
	}

	@JsonIgnore
	public Podcast getPodcast() {
		return podcast;
	}

}
