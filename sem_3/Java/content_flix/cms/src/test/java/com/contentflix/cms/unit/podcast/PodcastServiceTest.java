package com.contentflix.cms.unit.podcast;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.never;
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
import com.contentflix.cms.content.entity.AudioEpisode;
import com.contentflix.cms.content.entity.Podcast;
import com.contentflix.cms.content.repos.AudioEpisodeRepository;
import com.contentflix.cms.content.repos.PodcastRepository;
import com.contentflix.cms.content.service.ContentAccessDeniedException;
import com.contentflix.cms.content.service.ContentNotFoundException;
import com.contentflix.cms.content.service.PodcastService;
import com.contentflix.cms.user.entity.UserAccount;
import com.contentflix.cms.user.service.CurrentUser;

@ExtendWith(MockitoExtension.class)
class PodcastServiceTest {

	@Mock
	private PodcastRepository podcasts;

	@Mock
	private AudioEpisodeRepository episodes;

	@Mock
	private CurrentUser currentUser;

	@Mock
	private CommentRemoval commentRemoval;

	@Mock
	private UserAccount owner;

	@Mock
	private UserAccount other;

	private PodcastService podcastService;

	@BeforeEach
	void setUp() {
		podcastService = new PodcastService(podcasts, episodes, currentUser, commentRemoval);
	}

	@Test
	void createAssignsCurrentUserAsOwner() {
		Podcast podcast = podcast();
		when(currentUser.require()).thenReturn(owner);
		when(podcasts.save(podcast)).thenReturn(podcast);

		podcastService.create(podcast);

		org.junit.jupiter.api.Assertions.assertSame(owner, podcast.getOwner());
	}

	@Test
	void updateChangesFieldsForOwner() {
		Podcast existing = podcast();
		existing.setOwner(owner);
		when(podcasts.findById(1L)).thenReturn(Optional.of(existing));
		when(owner.getId()).thenReturn(1L);
		when(currentUser.require()).thenReturn(owner);
		when(podcasts.save(existing)).thenReturn(existing);

		Podcast updated = podcastService.update(1L, new Podcast("Новый", "https://example.com/new.mp3", "Борис"));

		assertEquals("Новый", updated.getTitle());
		assertEquals("https://example.com/new.mp3", updated.getAudioUrl());
		assertEquals("Борис", updated.getAuthor());
	}

	@Test
	void episodesThrowsWhenPodcastIsMissing() {
		when(podcasts.findById(4L)).thenReturn(Optional.empty());

		assertThrows(ContentNotFoundException.class, () -> podcastService.episodes(4L, PageRequest.of(0, 20)));
	}

	@Test
	void deleteRejectsAnotherUser() {
		Podcast podcast = podcast();
		podcast.setOwner(owner);
		when(podcasts.findById(1L)).thenReturn(Optional.of(podcast));
		when(owner.getId()).thenReturn(1L);
		when(other.getId()).thenReturn(2L);
		when(currentUser.require()).thenReturn(other);

		assertThrows(ContentAccessDeniedException.class, () -> podcastService.delete(1L));

		verify(commentRemoval, never()).deleteForContentAfterCommit(1L, ContentType.PODCAST);
		verify(podcasts, never()).delete(podcast);
	}

	@Test
	void deleteRemovesPodcastBeforeSchedulingCommentCleanup() {
		Podcast existing = podcast();
		existing.setOwner(owner);
		when(podcasts.findById(1L)).thenReturn(Optional.of(existing));
		when(owner.getId()).thenReturn(1L);
		when(currentUser.require()).thenReturn(owner);

		podcastService.delete(1L);

		InOrder order = inOrder(podcasts, commentRemoval);
		order.verify(podcasts).delete(existing);
		order.verify(commentRemoval).deleteForContentAfterCommit(1L, ContentType.PODCAST);
	}

	@Test
	void addEpisodeAttachesEpisodeForOwner() {
		Podcast podcast = podcast();
		podcast.setOwner(owner);
		when(podcasts.findById(1L)).thenReturn(Optional.of(podcast));
		when(owner.getId()).thenReturn(1L);
		when(currentUser.require()).thenReturn(owner);
		when(podcasts.save(podcast)).thenReturn(podcast);
		AudioEpisode episode = new AudioEpisode("Вступление", "https://example.com/audio-1.mp3", 1);

		podcastService.addEpisode(1L, episode);

		assertEquals(1, podcast.getEpisodes().size());
		verify(podcasts).save(podcast);
	}

	private Podcast podcast() {
		return new Podcast("Подкаст", "https://example.com/audio.mp3", "Анна");
	}

}
