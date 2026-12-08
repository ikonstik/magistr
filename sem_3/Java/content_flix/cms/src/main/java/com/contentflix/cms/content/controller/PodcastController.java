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

import com.contentflix.cms.content.entity.AudioEpisode;
import com.contentflix.cms.content.entity.Podcast;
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
	public Podcast create(@Valid @RequestBody Podcast podcast) {
		return podcastService.create(podcast);
	}

	@GetMapping("/{id}")
	public Podcast get(@PathVariable Long id) {
		return podcastService.get(id);
	}

	@GetMapping
	public List<Podcast> all(@RequestParam(required = false) String author) {
		if (author == null || author.isBlank()) {
			return podcastService.all();
		}
		return podcastService.byAuthor(author);
	}

	@PutMapping("/{id}")
	public Podcast update(@PathVariable Long id, @Valid @RequestBody Podcast podcast) {
		return podcastService.update(id, podcast);
	}

	@DeleteMapping("/{id}")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void delete(@PathVariable Long id) {
		podcastService.delete(id);
	}

	@GetMapping("/{id}/episodes")
	public List<AudioEpisode> episodes(@PathVariable Long id) {
		return podcastService.episodes(id);
	}

	@PostMapping("/{id}/episodes")
	@ResponseStatus(HttpStatus.CREATED)
	public AudioEpisode addEpisode(@PathVariable Long id, @Valid @RequestBody AudioEpisode episode) {
		podcastService.addEpisode(id, episode);
		return episode;
	}

}
