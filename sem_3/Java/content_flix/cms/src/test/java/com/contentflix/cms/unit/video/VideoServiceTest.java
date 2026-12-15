package com.contentflix.cms.unit.video;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Optional;

import org.springframework.data.domain.PageRequest;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InOrder;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.contentflix.cms.comment.CommentRemoval;
import com.contentflix.cms.comment.ContentType;
import com.contentflix.cms.content.entity.Video;
import com.contentflix.cms.content.entity.VideoEpisode;
import com.contentflix.cms.content.repos.VideoEpisodeRepository;
import com.contentflix.cms.content.repos.VideoRepository;
import com.contentflix.cms.content.service.ContentAccessDeniedException;
import com.contentflix.cms.content.service.ContentNotFoundException;
import com.contentflix.cms.content.service.VideoService;
import com.contentflix.cms.user.entity.UserAccount;
import com.contentflix.cms.user.service.CurrentUser;

@ExtendWith(MockitoExtension.class)
class VideoServiceTest {

	@Mock
	private VideoRepository videos;

	@Mock
	private VideoEpisodeRepository episodes;

	@Mock
	private CurrentUser currentUser;

	@Mock
	private CommentRemoval commentRemoval;

	@Mock
	private UserAccount owner;

	@Mock
	private UserAccount other;

	private VideoService videoService;

	@BeforeEach
	void setUp() {
		videoService = new VideoService(videos, episodes, currentUser, commentRemoval);
	}

	@Test
	void createAssignsCurrentUserAsOwner() {
		Video video = video();
		when(currentUser.require()).thenReturn(owner);
		when(videos.save(video)).thenReturn(video);

		videoService.create(video);

		org.junit.jupiter.api.Assertions.assertSame(owner, video.getOwner());
	}

	@Test
	void updateChangesFieldsForOwner() {
		Video existing = video();
		existing.setOwner(owner);
		when(videos.findById(1L)).thenReturn(Optional.of(existing));
		when(owner.getId()).thenReturn(1L);
		when(currentUser.require()).thenReturn(owner);
		when(videos.save(existing)).thenReturn(existing);

		Video updated = videoService.update(1L, new Video("Новый", "https://example.com/new.mp4", 90, "Борис"));

		assertEquals("Новый", updated.getTitle());
		assertEquals(90, updated.getDurationSeconds());
		assertEquals("Борис", updated.getAuthor());
	}

	@Test
	void deleteRemovesVideoBeforeSchedulingCommentCleanup() {
		Video existing = video();
		existing.setOwner(owner);
		when(videos.findById(1L)).thenReturn(Optional.of(existing));
		when(owner.getId()).thenReturn(1L);
		when(currentUser.require()).thenReturn(owner);

		videoService.delete(1L);

		InOrder order = inOrder(videos, commentRemoval);
		order.verify(videos).delete(existing);
		order.verify(commentRemoval).deleteForContentAfterCommit(1L, ContentType.VIDEO);
	}

	@Test
	void episodesThrowsWhenVideoIsMissing() {
		when(videos.findById(4L)).thenReturn(Optional.empty());

		assertThrows(ContentNotFoundException.class, () -> videoService.episodes(4L, PageRequest.of(0, 20)));
	}

	@Test
	void getThrowsWhenVideoIsMissing() {
		when(videos.findById(4L)).thenReturn(Optional.empty());

		assertThrows(ContentNotFoundException.class, () -> videoService.get(4L));
	}

	@Test
	void addEpisodeRejectsAnotherUser() {
		Video video = video();
		video.setOwner(owner);
		when(videos.findById(1L)).thenReturn(Optional.of(video));
		when(owner.getId()).thenReturn(1L);
		when(other.getId()).thenReturn(2L);
		when(currentUser.require()).thenReturn(other);

		assertThrows(ContentAccessDeniedException.class,
				() -> videoService.addEpisode(1L, episode()));
	}

	@Test
	void addEpisodeAttachesEpisodeForOwner() {
		Video video = video();
		video.setOwner(owner);
		when(videos.findById(1L)).thenReturn(Optional.of(video));
		when(owner.getId()).thenReturn(1L);
		when(currentUser.require()).thenReturn(owner);
		when(videos.save(video)).thenReturn(video);

		videoService.addEpisode(1L, episode());

		assertEquals(1, video.getEpisodes().size());
		assertEquals(1, video.getEpisodes().get(0).getEpisodeNumber());
	}

	private Video video() {
		return new Video("Выпуск", "https://example.com/video.mp4", 120, "Анна");
	}

	private VideoEpisode episode() {
		return new VideoEpisode("Начало", "https://example.com/part1.mp4", 1);
	}

}
