package com.contentflix.cms.comment;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

@Service
public class CommentRemoval {

	private final CommentRepository comments;
	private final ReplyRepository replies;

	public CommentRemoval(CommentRepository comments, ReplyRepository replies) {
		this.comments = comments;
		this.replies = replies;
	}

	public void deleteForContentAfterCommit(Long contentId, ContentType contentType) {
		if (!TransactionSynchronizationManager.isSynchronizationActive()) {
			deleteForContent(contentId, contentType);
			return;
		}
		TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
			@Override
			public void afterCommit() {
				deleteForContent(contentId, contentType);
			}
		});
	}

	public void deleteForContent(Long contentId, ContentType contentType) {
		List<String> ids = comments.findByContentIdAndContentType(contentId, contentType).stream()
				.map(Comment::getId)
				.filter(id -> id != null && !id.isBlank())
				.toList();
		if (ids.isEmpty()) {
			return;
		}
		replies.deleteByCommentIdIn(ids);
		comments.deleteAllById(ids);
	}

}
