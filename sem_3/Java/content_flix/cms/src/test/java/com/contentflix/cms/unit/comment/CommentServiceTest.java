package com.contentflix.cms.unit.comment;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.contentflix.cms.comment.Comment;
import com.contentflix.cms.comment.CommentRepository;
import com.contentflix.cms.comment.CommentRequest;
import com.contentflix.cms.comment.CommentService;
import com.contentflix.cms.comment.ContentType;
import com.contentflix.cms.comment.InvalidCommentMetadataException;
import com.contentflix.cms.comment.Reply;
import com.contentflix.cms.comment.ReplyRepository;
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
	private ReplyRepository replies;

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
		commentService = new CommentService(
				comments, replies, currentUser, articleService, videoService, podcastService, meters);
	}

	@Test
	void createIncrementsCounterAfterSave() {
		when(articleService.get(5L)).thenReturn(new Article());
		when(currentUser.id()).thenReturn(1L);
		when(currentUser.username()).thenReturn("anna");
		when(comments.save(any())).thenAnswer(invocation -> invocation.getArgument(0));

		Comment saved = commentService.create(new CommentRequest(5L, ContentType.ARTICLE, "Интересно", null));

		assertEquals(1L, saved.getAuthorId());
		assertEquals(1.0, meters.counter("comments.created").count());
	}

	@Test
	void createStoresScalarMetadata() {
		when(articleService.get(5L)).thenReturn(new Article());
		when(currentUser.id()).thenReturn(1L);
		when(currentUser.username()).thenReturn("anna");
		when(comments.save(any())).thenAnswer(invocation -> invocation.getArgument(0));

		Comment saved = commentService.create(new CommentRequest(
				5L, ContentType.ARTICLE, "Интересно", Map.of("source", "web", "score", 1)));

		assertEquals("web", saved.getMetadata().get("source"));
		assertEquals(1, saved.getMetadata().get("score"));
	}

	@Test
	void createRejectsMetadataBeforeSaving() {
		Map<String, Object> metadata = new HashMap<>();
		for (int i = 0; i < 9; i++) {
			metadata.put("key" + i, "v");
		}

		assertThrows(InvalidCommentMetadataException.class,
				() -> commentService.create(new CommentRequest(5L, ContentType.ARTICLE, "Текст", metadata)));
		verify(comments, never()).save(any());
	}

	@Test
	void createRejectsMissingContent() {
		when(videoService.get(9L)).thenThrow(new ContentNotFoundException("Video not found: 9"));

		assertThrows(ContentNotFoundException.class,
				() -> commentService.create(new CommentRequest(9L, ContentType.VIDEO, "Нет", null)));
		assertEquals(0.0, meters.counter("comments.created").count());
	}

	@Test
	void addReplyInsertsReplyWithoutRewritingComment() {
		Comment comment = storedComment();
		when(comments.findById("c1")).thenReturn(Optional.of(comment));
		when(currentUser.id()).thenReturn(1L);
		when(currentUser.username()).thenReturn("anna");
		Reply stored = new Reply();
		stored.setText("Согласен");
		when(replies.findByCommentIdOrderByCreatedAtAsc("c1")).thenReturn(List.of(stored));

		Comment updated = commentService.addReply("c1", new com.contentflix.cms.comment.ReplyRequest("Согласен"));

		ArgumentCaptor<Reply> captor = ArgumentCaptor.forClass(Reply.class);
		verify(replies).save(captor.capture());
		assertEquals("c1", captor.getValue().getCommentId());
		assertEquals("Согласен", captor.getValue().getText());
		assertEquals(1L, captor.getValue().getAuthorId());
		assertEquals(1, updated.getReplies().size());
		assertEquals("Согласен", updated.getReplies().get(0).getText());
		verify(comments, never()).save(any());
		assertEquals(0.0, meters.counter("comments.created").count());
	}

	@Test
	void byContentAttachesRepliesFromTheirCollection() {
		when(podcastService.get(3L)).thenReturn(new com.contentflix.cms.content.entity.Podcast());
		Comment comment = storedComment();
		comment.setContentId(3L);
		comment.setContentType(ContentType.PODCAST);
		Pageable pageable = PageRequest.of(0, 20);
		when(comments.findByContentIdAndContentType(3L, ContentType.PODCAST, pageable))
				.thenReturn(new PageImpl<>(List.of(comment), pageable, 1));
		Reply reply = new Reply();
		reply.setCommentId("c1");
		reply.setText("Согласен");
		when(replies.findByCommentIdInOrderByCreatedAtAsc(List.of("c1"))).thenReturn(List.of(reply));

		Page<Comment> found = commentService.byContent(3L, ContentType.PODCAST, pageable);

		assertEquals(1, found.getContent().get(0).getReplies().size());
		assertEquals("Согласен", found.getContent().get(0).getReplies().get(0).getText());
	}

	@Test
	void byContentChecksThatPodcastExists() {
		when(podcastService.get(3L)).thenReturn(new com.contentflix.cms.content.entity.Podcast());
		Pageable pageable = PageRequest.of(0, 20);
		when(comments.findByContentIdAndContentType(3L, ContentType.PODCAST, pageable))
				.thenReturn(new PageImpl<>(List.of(), pageable, 0));

		assertEquals(0, commentService.byContent(3L, ContentType.PODCAST, pageable).getContent().size());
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
		when(currentUser.id()).thenReturn(2L);
		when(articleService.ownerId(5L)).thenReturn(2L);

		commentService.delete("c1");

		verify(comments).delete(comment);
		verify(replies).deleteByCommentId("c1");
	}

	@Test
	void deleteRejectsStranger() {
		Comment comment = storedComment();
		when(comments.findById("c1")).thenReturn(Optional.of(comment));
		when(currentUser.id()).thenReturn(3L);
		when(articleService.ownerId(5L)).thenReturn(2L);

		assertThrows(ContentAccessDeniedException.class, () -> commentService.delete("c1"));
	}

	@Test
	void deleteAllowsCommentAuthor() {
		Comment comment = storedComment();
		when(comments.findById("c1")).thenReturn(Optional.of(comment));
		when(currentUser.id()).thenReturn(1L);
		when(articleService.ownerId(5L)).thenReturn(2L);

		commentService.delete("c1");

		verify(comments).delete(comment);
		verify(replies).deleteByCommentId("c1");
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
