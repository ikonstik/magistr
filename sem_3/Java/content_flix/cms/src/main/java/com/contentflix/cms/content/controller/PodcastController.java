package com.contentflix.cms.content.controller;

import jakarta.validation.Valid;

import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.contentflix.cms.common.PageResponse;
import com.contentflix.cms.common.Pages;
import com.contentflix.cms.content.dto.EpisodeRequest;
import com.contentflix.cms.content.dto.EpisodeResponse;
import com.contentflix.cms.content.dto.PodcastRequest;
import com.contentflix.cms.content.dto.PodcastResponse;
import com.contentflix.cms.content.service.PodcastService;

@RestController
@RequestMapping("/api/podcasts")
public class PodcastController {

	private final PodcastService podcastService;

	public PodcastController(PodcastService podcastService) {
		this.podcastService = podcastService;
	}

	@PostMapping
	@ResponseStatus(HttpStatus.CREATED)
	public PodcastResponse create(@Valid @RequestBody PodcastRequest request) {
		return PodcastResponse.from(podcastService.create(request.toEntity()));
	}

	@GetMapping("/{id}")
	public PodcastResponse get(@PathVariable Long id) {
		return PodcastResponse.from(podcastService.get(id));
	}

	@GetMapping
	public PageResponse<PodcastResponse> all(
			@RequestParam(required = false) String author,
			@RequestParam(defaultValue = "0") int page,
			@RequestParam(defaultValue = "20") int size) {
		Pageable pageable = Pages.of(page, size, Sort.by("id"));
		if (author == null || author.isBlank()) {
			return Pages.map(podcastService.all(pageable), PodcastResponse::from);
		}
		return Pages.map(podcastService.byAuthor(author, pageable), PodcastResponse::from);
	}

	@PutMapping("/{id}")
	public PodcastResponse update(@PathVariable Long id, @Valid @RequestBody PodcastRequest request) {
		return PodcastResponse.from(podcastService.update(id, request.toEntity()));
	}

	@DeleteMapping("/{id}")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void delete(@PathVariable Long id) {
		podcastService.delete(id);
	}

	@GetMapping("/{id}/episodes")
	public PageResponse<EpisodeResponse> episodes(
			@PathVariable Long id,
			@RequestParam(defaultValue = "0") int page,
			@RequestParam(defaultValue = "20") int size) {
		Pageable pageable = Pages.of(page, size, Sort.by("episodeNumber"));
		return Pages.map(podcastService.episodes(id, pageable), EpisodeResponse::from);
	}

	@PostMapping("/{id}/episodes")
	@ResponseStatus(HttpStatus.CREATED)
	public EpisodeResponse addEpisode(@PathVariable Long id, @Valid @RequestBody EpisodeRequest request) {
		return EpisodeResponse.from(podcastService.addEpisode(id, request.toAudioEpisode()));
	}

}
