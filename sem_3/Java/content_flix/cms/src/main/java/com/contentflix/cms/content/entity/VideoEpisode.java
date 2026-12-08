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
		name = "video_episodes",
		uniqueConstraints = @UniqueConstraint(columnNames = {"video_id", "episode_number"})
)
public class VideoEpisode extends Episode {

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "video_id", nullable = false)
	private Video video;

	public VideoEpisode() {
	}

	public VideoEpisode(String title, String url, Integer episodeNumber) {
		super(title, url, episodeNumber);
	}

	void attachTo(Video video) {
		this.video = video;
	}

	void detach() {
		this.video = null;
	}

	@JsonIgnore
	public Video getVideo() {
		return video;
	}

}
