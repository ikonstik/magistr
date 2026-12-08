package com.contentflix.cms.comment;

import java.time.Instant;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Service;

import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;

import com.contentflix.cms.content.service.ArticleService;
import com.contentflix.cms.content.service.ContentAccessDeniedException;
import com.contentflix.cms.content.service.ContentNotFoundException;
import com.contentflix.cms.content.service.PodcastService;
import com.contentflix.cms.content.service.VideoService;
import com.contentflix.cms.user.entity.UserAccount;
import com.contentflix.cms.user.service.CurrentUser;

@Service
public class CommentService {

	private final CommentRepository comments;
	private final CurrentUser currentUser;
	private final ArticleService articleService;
	private final VideoService videoService;
	private final PodcastService podcastService;
	private final Counter commentsCreated;

	public CommentService(
			CommentRepository comments,
			CurrentUser currentUser,
			ArticleService articleService,
			VideoService videoService,
			PodcastService podcastService,
			MeterRegistry meterRegistry) {
		this.comments = comments;
		this.currentUser = currentUser;
		this.articleService = articleService;
		this.videoService = videoService;
		this.podcastService = podcastService;
		this.commentsCreated = Counter.builder("comments.created")
				.description("Successfully saved comments")
				.register(meterRegistry);
	}

	public Comment create(CommentRequest request) {
		requireContent(request.contentId(), request.contentType());
		UserAccount author = currentUser.require();
		Comment comment = new Comment();
		comment.setContentId(request.contentId());
		comment.setContentType(request.contentType());
		comment.setAuthorId(author.getId());
		comment.setAuthorUsername(author.getUsername());
		comment.setText(request.text());
		comment.setCreatedAt(Instant.now());
		comment.setReplies(new ArrayList<>());
		comment.setMetadata(request.metadata() == null ? new HashMap<>() : new HashMap<>(request.metadata()));
		Comment saved = comments.save(comment);
		commentsCreated.increment();
		return saved;
	}

	public List<Comment> byContent(Long contentId, ContentType contentType) {
		requireContent(contentId, contentType);
		return comments.findByContentIdAndContentType(contentId, contentType);
	}

	public Comment addReply(String commentId, ReplyRequest request) {
		Comment comment = get(commentId);
		UserAccount author = currentUser.require();
		Reply reply = new Reply();
		reply.setId(UUID.randomUUID().toString());
		reply.setAuthorId(author.getId());
		reply.setAuthorUsername(author.getUsername());
		reply.setText(request.text());
		reply.setCreatedAt(Instant.now());
		if (comment.getReplies() == null) {
			comment.setReplies(new ArrayList<>());
		}
		comment.getReplies().add(reply);
		return comments.save(comment);
	}

	public void delete(String commentId) {
		Comment comment = get(commentId);
		UserAccount current = currentUser.require();
		Long ownerId = ownerId(comment.getContentId(), comment.getContentType());
		boolean author = current.getId().equals(comment.getAuthorId());
		boolean owner = current.getId().equals(ownerId);
		if (!author && !owner) {
			throw new ContentAccessDeniedException("You can delete only your own comment");
		}
		comments.delete(comment);
	}

	private Comment get(String commentId) {
		return comments.findById(commentId)
				.orElseThrow(() -> new ContentNotFoundException("Comment not found: " + commentId));
	}

	private void requireContent(Long contentId, ContentType contentType) {
		switch (contentType) {
			case ARTICLE -> articleService.get(contentId);
			case VIDEO -> videoService.get(contentId);
			case PODCAST -> podcastService.get(contentId);
		}
	}

	private Long ownerId(Long contentId, ContentType contentType) {
		return switch (contentType) {
			case ARTICLE -> articleService.ownerId(contentId);
			case VIDEO -> videoService.ownerId(contentId);
			case PODCAST -> podcastService.ownerId(contentId);
		};
	}

}
