package com.contentflix.cms.unit.article;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.LocalDate;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.contentflix.cms.content.entity.Article;
import com.contentflix.cms.content.repos.ArticleRepository;
import com.contentflix.cms.content.service.ArticleService;
import com.contentflix.cms.content.service.ContentAccessDeniedException;
import com.contentflix.cms.content.service.ContentNotFoundException;
import com.contentflix.cms.user.entity.UserAccount;
import com.contentflix.cms.user.service.CurrentUser;

@ExtendWith(MockitoExtension.class)
class ArticleServiceTest {

	@Mock
	private ArticleRepository articles;

	@Mock
	private CurrentUser currentUser;

	@Mock
	private UserAccount owner;

	@Mock
	private UserAccount other;

	private ArticleService articleService;

	@BeforeEach
	void setUp() {
		articleService = new ArticleService(articles, currentUser);
	}

	@Test
	void createAssignsCurrentUserAsOwner() {
		Article article = article("Заметка");
		when(currentUser.require()).thenReturn(owner);
		when(articles.save(article)).thenReturn(article);

		articleService.create(article);

		assertSame(owner, article.getOwner());
	}

	@Test
	void getThrowsWhenArticleIsMissing() {
		when(articles.findById(9L)).thenReturn(Optional.empty());

		assertThrows(ContentNotFoundException.class, () -> articleService.get(9L));
	}

	@Test
	void updateRejectsAnotherUser() {
		Article existing = article("Старая");
		existing.setOwner(owner);
		when(articles.findById(1L)).thenReturn(Optional.of(existing));
		when(owner.getId()).thenReturn(1L);
		when(other.getId()).thenReturn(2L);
		when(currentUser.require()).thenReturn(other);

		assertThrows(ContentAccessDeniedException.class, () -> articleService.update(1L, article("Новая")));
	}

	@Test
	void updateCopiesFieldsForOwner() {
		Article existing = article("Старая");
		existing.setOwner(owner);
		when(articles.findById(1L)).thenReturn(Optional.of(existing));
		when(owner.getId()).thenReturn(1L);
		when(currentUser.require()).thenReturn(owner);
		when(articles.save(existing)).thenReturn(existing);

		Article updated = articleService.update(1L, new Article("Новая", "Другой текст", "Борис", java.time.LocalDate.of(2026, 1, 2)));

		assertEquals("Новая", updated.getTitle());
		assertEquals("Другой текст", updated.getText());
		assertEquals("Борис", updated.getAuthor());
		assertEquals(java.time.LocalDate.of(2026, 1, 2), updated.getPublishedAt());
	}

	@Test
	void byAuthorReadsRepository() {
		when(articles.findByAuthor("Анна")).thenReturn(java.util.List.of(article("Заметка")));

		assertEquals(1, articleService.byAuthor("Анна").size());
	}

	@Test
	void deleteRemovesOwnedArticle() {
		Article existing = article("Своя");
		existing.setOwner(owner);
		when(articles.findById(1L)).thenReturn(Optional.of(existing));
		when(owner.getId()).thenReturn(1L);
		when(currentUser.require()).thenReturn(owner);

		articleService.delete(1L);

		verify(articles).delete(existing);
	}

	private Article article(String title) {
		return new Article(title, "Текст", "Анна", LocalDate.of(2026, 11, 28));
	}

}
