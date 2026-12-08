package com.contentflix.cms.content.entity;

import jakarta.persistence.Column;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.MappedSuperclass;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import org.hibernate.validator.constraints.URL;

import com.fasterxml.jackson.annotation.JsonProperty;

import io.swagger.v3.oas.annotations.media.Schema;

@MappedSuperclass
public abstract class Episode {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@JsonProperty(access = JsonProperty.Access.READ_ONLY)
	@Schema(accessMode = Schema.AccessMode.READ_ONLY)
	private Long id;

	@NotBlank
	@Size(max = 300)
	@Column(nullable = false, length = 300)
	private String title;

	@NotBlank
	@URL
	@Schema(example = "https://example.com/episode.mp4")
	@Column(nullable = false, length = 2000)
	private String url;

	@NotNull
	@Positive
	@Column(name = "episode_number", nullable = false)
	private Integer episodeNumber;

	public Episode() {
	}

	public Episode(String title, String url, Integer episodeNumber) {
		this.title = title;
		this.url = url;
		this.episodeNumber = episodeNumber;
	}

	public Long getId() {
		return id;
	}

	public String getTitle() {
		return title;
	}

	public void setTitle(String title) {
		this.title = title;
	}

	public String getUrl() {
		return url;
	}

	public void setUrl(String url) {
		this.url = url;
	}

	public Integer getEpisodeNumber() {
		return episodeNumber;
	}

	public void setEpisodeNumber(Integer episodeNumber) {
		this.episodeNumber = episodeNumber;
	}

}
