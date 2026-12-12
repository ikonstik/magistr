package com.contentflix.cms.comment;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;

import com.contentflix.cms.content.service.ArticleService;
import com.contentflix.cms.content.service.ContentAccessDeniedException;
import com.contentflix.cms.content.service.ContentNotFoundException;
import com.contentflix.cms.content.service.PodcastService;
import com.contentflix.cms.content.service.VideoService;
import com.contentflix.cms.user.service.CurrentUser;

@Service
public class CommentService {

	private final CommentRepository comments;
	private final ReplyRepository replies;
	private final CurrentUser currentUser;
	private final ArticleService articleService;
	private final VideoService videoService;
	private final PodcastService podcastService;
	private final Counter commentsCreated;

	public CommentService(
			CommentRepository comments,
			ReplyRepository replies,
			CurrentUser currentUser,
			ArticleService articleService,
			VideoService videoService,
			PodcastService podcastService,
			MeterRegistry meterRegistry) {
		this.comments = comments;
		this.replies = replies;
		this.currentUser = currentUser;
		this.articleService = articleService;
		this.videoService = videoService;
		this.podcastService = podcastService;
		this.commentsCreated = Counter.builder("comments.created")
				.description("Successfully saved comments")
				.register(meterRegistry);
	}

	public Comment create(CommentRequest request) {
		Map<String, Object> metadata = CommentMetadata.copy(request.metadata());
		requireContent(request.contentId(), request.contentType());
		Comment comment = new Comment();
		comment.setContentId(request.contentId());
		comment.setContentType(request.contentType());
		comment.setAuthorId(currentUser.id());
		comment.setAuthorUsername(currentUser.username());
		comment.setText(request.text());
		comment.setCreatedAt(Instant.now());
		comment.setReplies(new ArrayList<>());
		comment.setMetadata(metadata);
		Comment saved = comments.save(comment);
		commentsCreated.increment();
		return saved;
	}

	public Page<Comment> byContent(Long contentId, ContentType contentType, Pageable pageable) {
		requireContent(contentId, contentType);
		Page<Comment> found = comments.findByContentIdAndContentType(contentId, contentType, pageable);
		attachReplies(found.getContent());
		return found;
	}

	public Comment addReply(String commentId, ReplyRequest request) {
		Comment comment = get(commentId);
		Reply reply = new Reply();
		reply.setId(UUID.randomUUID().toString());
		reply.setCommentId(commentId);
		reply.setAuthorId(currentUser.id());
		reply.setAuthorUsername(currentUser.username());
		reply.setText(request.text());
		reply.setCreatedAt(Instant.now());
		replies.save(reply);
		comment.setReplies(new ArrayList<>(replies.findByCommentIdOrderByCreatedAtAsc(commentId)));
		return comment;
	}

	public void delete(String commentId) {
		Comment comment = get(commentId);
		Long currentId = currentUser.id();
		Long ownerId = ownerId(comment.getContentId(), comment.getContentType());
		boolean author = currentId.equals(comment.getAuthorId());
		boolean owner = currentId.equals(ownerId);
		if (!author && !owner) {
			throw new ContentAccessDeniedException("You can delete only your own comment");
		}
		comments.delete(comment);
		replies.deleteByCommentId(commentId);
	}

	private void attachReplies(List<Comment> found) {
		if (found.isEmpty()) {
			return;
		}
		List<String> ids = found.stream()
				.map(Comment::getId)
				.filter(id -> id != null && !id.isBlank())
				.toList();
		if (ids.isEmpty()) {
			return;
		}
		Map<String, List<Reply>> byComment = replies.findByCommentIdInOrderByCreatedAtAsc(ids).stream()
				.collect(Collectors.groupingBy(Reply::getCommentId));
		for (Comment comment : found) {
			comment.setReplies(new ArrayList<>(byComment.getOrDefault(comment.getId(), List.of())));
		}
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
