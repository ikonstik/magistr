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
import com.contentflix.cms.content.dto.VideoRequest;
import com.contentflix.cms.content.dto.VideoResponse;
import com.contentflix.cms.content.service.VideoService;

@RestController
@RequestMapping("/api/videos")
public class VideoController {

	private final VideoService videoService;

	public VideoController(VideoService videoService) {
		this.videoService = videoService;
	}

	@PostMapping
	@ResponseStatus(HttpStatus.CREATED)
	public VideoResponse create(@Valid @RequestBody VideoRequest request) {
		return VideoResponse.from(videoService.create(request.toEntity()));
	}

	@GetMapping("/{id}")
	public VideoResponse get(@PathVariable Long id) {
		return VideoResponse.from(videoService.get(id));
	}

	@GetMapping
	public PageResponse<VideoResponse> all(
			@RequestParam(required = false) String author,
			@RequestParam(defaultValue = "0") int page,
			@RequestParam(defaultValue = "20") int size) {
		Pageable pageable = Pages.of(page, size, Sort.by("id"));
		if (author == null || author.isBlank()) {
			return Pages.map(videoService.all(pageable), VideoResponse::from);
		}
		return Pages.map(videoService.byAuthor(author, pageable), VideoResponse::from);
	}

	@PutMapping("/{id}")
	public VideoResponse update(@PathVariable Long id, @Valid @RequestBody VideoRequest request) {
		return VideoResponse.from(videoService.update(id, request.toEntity()));
	}

	@DeleteMapping("/{id}")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void delete(@PathVariable Long id) {
		videoService.delete(id);
	}

	@GetMapping("/{id}/episodes")
	public PageResponse<EpisodeResponse> episodes(
			@PathVariable Long id,
			@RequestParam(defaultValue = "0") int page,
			@RequestParam(defaultValue = "20") int size) {
		Pageable pageable = Pages.of(page, size, Sort.by("episodeNumber"));
		return Pages.map(videoService.episodes(id, pageable), EpisodeResponse::from);
	}

	@PostMapping("/{id}/episodes")
	@ResponseStatus(HttpStatus.CREATED)
	public EpisodeResponse addEpisode(@PathVariable Long id, @Valid @RequestBody EpisodeRequest request) {
		return EpisodeResponse.from(videoService.addEpisode(id, request.toVideoEpisode()));
	}

}
