package com.contentflix.cms.content.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.contentflix.cms.comment.CommentRemoval;
import com.contentflix.cms.comment.ContentType;
import com.contentflix.cms.content.entity.Video;
import com.contentflix.cms.content.entity.VideoEpisode;
import com.contentflix.cms.content.repos.VideoEpisodeRepository;
import com.contentflix.cms.content.repos.VideoRepository;
import com.contentflix.cms.user.entity.UserAccount;
import com.contentflix.cms.user.service.CurrentUser;

@Service
@Transactional(readOnly = true)
public class VideoService {

	private final VideoRepository videoRepository;
	private final VideoEpisodeRepository videoEpisodeRepository;
	private final CurrentUser currentUser;
	private final CommentRemoval commentRemoval;

	public VideoService(
			VideoRepository videoRepository,
			VideoEpisodeRepository episodes,
			CurrentUser currentUser,
			CommentRemoval commentRemoval) {
		this.videoRepository = videoRepository;
		this.videoEpisodeRepository = episodes;
		this.currentUser = currentUser;
		this.commentRemoval = commentRemoval;
	}

	@Transactional
	public Video create(Video video) {
		video.setOwner(currentUser.require());
		return videoRepository.save(video);
	}

	public Video get(Long id) {
		return videoRepository.findById(id)
				.orElseThrow(() -> new ContentNotFoundException("Video not found: " + id));
	}

	public Long ownerId(Long id) {
		return get(id).getOwner().getId();
	}

	public Page<Video> all(Pageable pageable) {
		return videoRepository.findAll(pageable);
	}

	public Page<Video> byAuthor(String author, Pageable pageable) {
		return videoRepository.findByAuthor(author, pageable);
	}

	public Page<VideoEpisode> episodes(Long videoId, Pageable pageable) {
		get(videoId);
		return videoEpisodeRepository.findByVideoId(videoId, pageable);
	}

	@Transactional
	public Video update(Long id, Video changes) {
		Video video = get(id);
		requireOwner(video.getOwner());
		video.setTitle(changes.getTitle());
		video.setUrl(changes.getUrl());
		video.setDurationSeconds(changes.getDurationSeconds());
		video.setAuthor(changes.getAuthor());
		return videoRepository.save(video);
	}

	@Transactional
	public VideoEpisode addEpisode(Long videoId, VideoEpisode episode) {
		Video video = get(videoId);
		requireOwner(video.getOwner());
		video.addEpisode(episode);
		videoRepository.save(video);
		return episode;
	}

	@Transactional
	public void delete(Long id) {
		Video video = get(id);
		requireOwner(video.getOwner());
		videoRepository.delete(video);
		commentRemoval.deleteForContentAfterCommit(id, ContentType.VIDEO);
	}

	private void requireOwner(UserAccount owner) {
		if (owner == null || !owner.getId().equals(currentUser.require().getId())) {
			throw new ContentAccessDeniedException("You can change only your own content");
		}
	}

}
