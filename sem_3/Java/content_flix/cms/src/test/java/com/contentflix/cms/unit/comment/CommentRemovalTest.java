package com.contentflix.cms.unit.comment;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InOrder;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import com.contentflix.cms.comment.Comment;
import com.contentflix.cms.comment.CommentRemoval;
import com.contentflix.cms.comment.CommentRepository;
import com.contentflix.cms.comment.ContentType;
import com.contentflix.cms.comment.ReplyRepository;

@ExtendWith(MockitoExtension.class)
class CommentRemovalTest {

	@Mock
	private CommentRepository comments;

	@Mock
	private ReplyRepository replies;

	@Test
	void deletesRepliesBeforeComments() {
		Comment comment = new Comment();
		comment.setId("c1");
		when(comments.findByContentIdAndContentType(5L, ContentType.ARTICLE)).thenReturn(List.of(comment));
		CommentRemoval removal = new CommentRemoval(comments, replies);

		removal.deleteForContent(5L, ContentType.ARTICLE);

		InOrder order = inOrder(replies, comments);
		order.verify(replies).deleteByCommentIdIn(List.of("c1"));
		order.verify(comments).deleteAllById(List.of("c1"));
	}

	@Test
	void deletesCommentsOnlyAfterCommit() {
		when(comments.findByContentIdAndContentType(5L, ContentType.ARTICLE)).thenReturn(List.of());
		CommentRemoval removal = new CommentRemoval(comments, replies);
		TransactionSynchronizationManager.initSynchronization();
		try {
			removal.deleteForContentAfterCommit(5L, ContentType.ARTICLE);

			verify(comments, never()).findByContentIdAndContentType(5L, ContentType.ARTICLE);

			TransactionSynchronizationManager.getSynchronizations()
					.forEach(TransactionSynchronization::afterCommit);

			verify(comments).findByContentIdAndContentType(5L, ContentType.ARTICLE);
		} finally {
			TransactionSynchronizationManager.clearSynchronization();
		}
	}

	@Test
	void keepsCommentsWhenCommitDoesNotHappen() {
		CommentRemoval removal = new CommentRemoval(comments, replies);
		TransactionSynchronizationManager.initSynchronization();
		try {
			removal.deleteForContentAfterCommit(5L, ContentType.ARTICLE);

			verify(comments, never()).findByContentIdAndContentType(5L, ContentType.ARTICLE);
		} finally {
			TransactionSynchronizationManager.clearSynchronization();
		}
	}

	@Test
	void doesNothingWhenContentHasNoComments() {
		when(comments.findByContentIdAndContentType(5L, ContentType.VIDEO)).thenReturn(List.of());
		CommentRemoval removal = new CommentRemoval(comments, replies);

		removal.deleteForContent(5L, ContentType.VIDEO);

		verify(replies, never()).deleteByCommentIdIn(any());
		verify(comments, never()).deleteAllById(any());
	}

}
