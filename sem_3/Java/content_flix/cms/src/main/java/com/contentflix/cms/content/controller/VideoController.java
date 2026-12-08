package com.contentflix.cms.content.controller;

import java.util.List;

import jakarta.validation.Valid;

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

import com.contentflix.cms.content.entity.Video;
import com.contentflix.cms.content.entity.VideoEpisode;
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
	public Video create(@Valid @RequestBody Video video) {
		return videoService.create(video);
	}

	@GetMapping("/{id}")
	public Video get(@PathVariable Long id) {
		return videoService.get(id);
	}

	@GetMapping
	public List<Video> all(@RequestParam(required = false) String author) {
		if (author == null || author.isBlank()) {
			return videoService.all();
		}
		return videoService.byAuthor(author);
	}

	@PutMapping("/{id}")
	public Video update(@PathVariable Long id, @Valid @RequestBody Video video) {
		return videoService.update(id, video);
	}

	@DeleteMapping("/{id}")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void delete(@PathVariable Long id) {
		videoService.delete(id);
	}

	@GetMapping("/{id}/episodes")
	public List<VideoEpisode> episodes(@PathVariable Long id) {
		return videoService.episodes(id);
	}

	@PostMapping("/{id}/episodes")
	@ResponseStatus(HttpStatus.CREATED)
	public VideoEpisode addEpisode(@PathVariable Long id, @Valid @RequestBody VideoEpisode episode) {
		videoService.addEpisode(id, episode);
		return episode;
	}

}
