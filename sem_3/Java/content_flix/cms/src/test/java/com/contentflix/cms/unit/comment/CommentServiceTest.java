package com.contentflix.cms.unit.comment;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.contentflix.cms.comment.Comment;
import com.contentflix.cms.comment.CommentRepository;
import com.contentflix.cms.comment.CommentRequest;
import com.contentflix.cms.comment.CommentService;
import com.contentflix.cms.comment.ContentType;
import com.contentflix.cms.content.entity.Article;
import com.contentflix.cms.content.service.ArticleService;
import com.contentflix.cms.content.service.ContentAccessDeniedException;
import com.contentflix.cms.content.service.ContentNotFoundException;
import com.contentflix.cms.content.service.PodcastService;
import com.contentflix.cms.content.service.VideoService;
import com.contentflix.cms.user.entity.UserAccount;
import com.contentflix.cms.user.service.CurrentUser;

import io.micrometer.core.instrument.simple.SimpleMeterRegistry;

@ExtendWith(MockitoExtension.class)
class CommentServiceTest {

	@Mock
	private CommentRepository comments;

	@Mock
	private CurrentUser currentUser;

	@Mock
	private ArticleService articleService;

	@Mock
	private VideoService videoService;

	@Mock
	private PodcastService podcastService;

	@Mock
	private UserAccount author;

	@Mock
	private UserAccount stranger;

	@Mock
	private UserAccount contentOwner;

	private SimpleMeterRegistry meters;
	private CommentService commentService;

	@BeforeEach
	void setUp() {
		meters = new SimpleMeterRegistry();
		commentService = new CommentService(comments, currentUser, articleService, videoService, podcastService, meters);
	}

	@Test
	void createIncrementsCounterAfterSave() {
		when(articleService.get(5L)).thenReturn(new Article());
		when(author.getId()).thenReturn(1L);
		when(author.getUsername()).thenReturn("anna");
		when(currentUser.require()).thenReturn(author);
		when(comments.save(org.mockito.ArgumentMatchers.any())).thenAnswer(invocation -> invocation.getArgument(0));

		Comment saved = commentService.create(new CommentRequest(5L, ContentType.ARTICLE, "Интересно", null));

		assertEquals(1L, saved.getAuthorId());
		assertEquals(1.0, meters.counter("comments.created").count());
	}

	@Test
	void createRejectsMissingContent() {
		when(videoService.get(9L)).thenThrow(new ContentNotFoundException("Video not found: 9"));

		assertThrows(ContentNotFoundException.class,
				() -> commentService.create(new CommentRequest(9L, ContentType.VIDEO, "Нет", null)));
		assertEquals(0.0, meters.counter("comments.created").count());
	}

	@Test
	void addReplyAppendsReplyWithoutCountingNewComment() {
		Comment comment = storedComment();
		comment.setReplies(null);
		when(comments.findById("c1")).thenReturn(Optional.of(comment));
		when(author.getId()).thenReturn(1L);
		when(author.getUsername()).thenReturn("anna");
		when(currentUser.require()).thenReturn(author);
		when(comments.save(org.mockito.ArgumentMatchers.any())).thenAnswer(invocation -> invocation.getArgument(0));

		Comment updated = commentService.addReply("c1", new com.contentflix.cms.comment.ReplyRequest("Согласен"));

		assertEquals(1, updated.getReplies().size());
		assertEquals("Согласен", updated.getReplies().get(0).getText());
		assertEquals(0.0, meters.counter("comments.created").count());
	}

	@Test
	void byContentChecksThatPodcastExists() {
		when(podcastService.get(3L)).thenReturn(new com.contentflix.cms.content.entity.Podcast());
		when(comments.findByContentIdAndContentType(3L, ContentType.PODCAST)).thenReturn(java.util.List.of());

		assertEquals(0, commentService.byContent(3L, ContentType.PODCAST).size());
	}

	@Test
	void deleteRejectsMissingComment() {
		when(comments.findById("missing")).thenReturn(Optional.empty());

		assertThrows(ContentNotFoundException.class, () -> commentService.delete("missing"));
	}

	@Test
	void deleteAllowsContentOwner() {
		Comment comment = storedComment();
		when(comments.findById("c1")).thenReturn(Optional.of(comment));
		when(contentOwner.getId()).thenReturn(2L);
		when(currentUser.require()).thenReturn(contentOwner);
		when(articleService.ownerId(5L)).thenReturn(2L);

		commentService.delete("c1");

		verify(comments).delete(comment);
	}

	@Test
	void deleteRejectsStranger() {
		Comment comment = storedComment();
		when(comments.findById("c1")).thenReturn(Optional.of(comment));
		when(stranger.getId()).thenReturn(3L);
		when(currentUser.require()).thenReturn(stranger);
		when(articleService.ownerId(5L)).thenReturn(2L);

		assertThrows(ContentAccessDeniedException.class, () -> commentService.delete("c1"));
	}

	@Test
	void deleteAllowsCommentAuthor() {
		Comment comment = storedComment();
		when(comments.findById("c1")).thenReturn(Optional.of(comment));
		when(author.getId()).thenReturn(1L);
		when(currentUser.require()).thenReturn(author);
		when(articleService.ownerId(5L)).thenReturn(2L);

		commentService.delete("c1");

		verify(comments).delete(comment);
	}

	private Comment storedComment() {
		Comment comment = new Comment();
		comment.setId("c1");
		comment.setAuthorId(1L);
		comment.setContentId(5L);
		comment.setContentType(ContentType.ARTICLE);
		return comment;
	}

}
