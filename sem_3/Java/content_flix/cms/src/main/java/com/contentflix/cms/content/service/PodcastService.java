package com.contentflix.cms.content.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.contentflix.cms.comment.CommentRemoval;
import com.contentflix.cms.comment.ContentType;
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
	private final CommentRemoval commentRemoval;

	public PodcastService(
			PodcastRepository podcastRepository,
			AudioEpisodeRepository audioEpisodeRepository,
			CurrentUser currentUser,
			CommentRemoval commentRemoval) {
		this.podcastRepository = podcastRepository;
		this.audioEpisodeRepository = audioEpisodeRepository;
		this.currentUser = currentUser;
		this.commentRemoval = commentRemoval;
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

	public Page<Podcast> all(Pageable pageable) {
		return podcastRepository.findAll(pageable);
	}

	public Page<Podcast> byAuthor(String author, Pageable pageable) {
		return podcastRepository.findByAuthor(author, pageable);
	}

	public Page<AudioEpisode> episodes(Long podcastId, Pageable pageable) {
		get(podcastId);
		return audioEpisodeRepository.findByPodcastId(podcastId, pageable);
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
	public AudioEpisode addEpisode(Long podcastId, AudioEpisode episode) {
		Podcast podcast = get(podcastId);
		requireOwner(podcast.getOwner());
		podcast.addEpisode(episode);
		podcastRepository.save(podcast);
		return episode;
	}

	@Transactional
	public void delete(Long id) {
		Podcast podcast = get(id);
		requireOwner(podcast.getOwner());
		podcastRepository.delete(podcast);
		commentRemoval.deleteForContentAfterCommit(id, ContentType.PODCAST);
	}

	private void requireOwner(UserAccount owner) {
		if (owner == null || !owner.getId().equals(currentUser.require().getId())) {
			throw new ContentAccessDeniedException("You can change only your own content");
		}
	}

}
