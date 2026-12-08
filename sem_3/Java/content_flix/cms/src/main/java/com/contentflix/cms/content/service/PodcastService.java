package com.contentflix.cms.content.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.contentflix.cms.content.entity.AudioEpisode;
import com.contentflix.cms.content.entity.Podcast;
import com.contentflix.cms.content.repos.AudioEpisodeRepository;
import com.contentflix.cms.content.repos.PodcastRepository;
import com.contentflix.cms.user.entity.UserAccount;
import com.contentflix.cms.user.service.CurrentUser;

@Service
@Transactional(readOnly = true)
public class PodcastService {

	private final PodcastRepository podcastRepository;
	private final AudioEpisodeRepository audioEpisodeRepository;
	private final CurrentUser currentUser;

	public PodcastService(PodcastRepository podcastRepository, AudioEpisodeRepository audioEpisodeRepository, CurrentUser currentUser) {
		this.podcastRepository = podcastRepository;
		this.audioEpisodeRepository = audioEpisodeRepository;
		this.currentUser = currentUser;
	}

	@Transactional
	public Podcast create(Podcast podcast) {
		podcast.setOwner(currentUser.require());
		return podcastRepository.save(podcast);
	}

	public Podcast get(Long id) {
		return podcastRepository.findById(id)
				.orElseThrow(() -> new ContentNotFoundException("Podcast not found: " + id));
	}

	public Long ownerId(Long id) {
		return get(id).getOwner().getId();
	}

	public List<Podcast> all() {
		return podcastRepository.findAll();
	}

	public List<Podcast> byAuthor(String author) {
		return podcastRepository.findByAuthor(author);
	}

	public List<AudioEpisode> episodes(Long podcastId) {
		get(podcastId);
		return audioEpisodeRepository.findByPodcastIdOrderByEpisodeNumberAsc(podcastId);
	}

	@Transactional
	public Podcast update(Long id, Podcast changes) {
		Podcast podcast = get(id);
		requireOwner(podcast.getOwner());
		podcast.setTitle(changes.getTitle());
		podcast.setAudioUrl(changes.getAudioUrl());
		podcast.setAuthor(changes.getAuthor());
		return podcastRepository.save(podcast);
	}

	@Transactional
	public Podcast addEpisode(Long podcastId, AudioEpisode episode) {
		Podcast podcast = get(podcastId);
		requireOwner(podcast.getOwner());
		podcast.addEpisode(episode);
		return podcastRepository.save(podcast);
	}

	@Transactional
	public void delete(Long id) {
		Podcast podcast = get(id);
		requireOwner(podcast.getOwner());
		podcastRepository.delete(podcast);
	}

	private void requireOwner(UserAccount owner) {
		if (owner == null || !owner.getId().equals(currentUser.require().getId())) {
			throw new ContentAccessDeniedException("You can change only your own content");
		}
	}

}
