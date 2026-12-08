package com.contentflix.cms.content.entity;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import org.hibernate.validator.constraints.URL;

import com.contentflix.cms.user.entity.UserAccount;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;

import io.swagger.v3.oas.annotations.media.Schema;

@Entity
@Table(name = "videos")
public class Video {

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
	@Schema(example = "https://example.com/video.mp4")
	@Column(nullable = false, length = 2000)
	private String url;

	@NotNull
	@Positive
	@Schema(example = "120")
	@Column(nullable = false)
	private Integer durationSeconds;

	@NotBlank
	@Size(max = 200)
	@Column(nullable = false, length = 200)
	private String author;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "owner_id", nullable = false)
	private UserAccount owner;

	@OneToMany(mappedBy = "video", cascade = CascadeType.ALL, orphanRemoval = true)
	@OrderBy("episodeNumber ASC")
	private List<VideoEpisode> episodes = new ArrayList<>();

	public Video() {
	}

	public Video(String title, String url, Integer durationSeconds, String author) {
		this.title = title;
		this.url = url;
		this.durationSeconds = durationSeconds;
		this.author = author;
	}

	public void addEpisode(VideoEpisode episode) {
		episodes.add(episode);
		episode.attachTo(this);
	}

	public void removeEpisode(VideoEpisode episode) {
		episodes.remove(episode);
		episode.detach();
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

	public Integer getDurationSeconds() {
		return durationSeconds;
	}

	public void setDurationSeconds(Integer durationSeconds) {
		this.durationSeconds = durationSeconds;
	}

	public String getAuthor() {
		return author;
	}

	public void setAuthor(String author) {
		this.author = author;
	}

	@JsonIgnore
	public UserAccount getOwner() {
		return owner;
	}

	@JsonIgnore
	public void setOwner(UserAccount owner) {
		this.owner = owner;
	}

	@JsonIgnore
	public List<VideoEpisode> getEpisodes() {
		return Collections.unmodifiableList(episodes);
	}

}
