package com.contentflix.cms.content.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.contentflix.cms.comment.CommentRemoval;
import com.contentflix.cms.comment.ContentType;
import com.contentflix.cms.content.entity.Article;
import com.contentflix.cms.content.repos.ArticleRepository;
import com.contentflix.cms.user.entity.UserAccount;
import com.contentflix.cms.user.service.CurrentUser;

@Service
@Transactional(readOnly = true)
public class ArticleService {

	private final ArticleRepository articleRepository;
	private final CurrentUser currentUser;
	private final CommentRemoval commentRemoval;

	public ArticleService(ArticleRepository articleRepository, CurrentUser currentUser, CommentRemoval commentRemoval) {
		this.articleRepository = articleRepository;
		this.currentUser = currentUser;
		this.commentRemoval = commentRemoval;
	}

	@Transactional
	public Article create(Article article) {
		article.setOwner(currentUser.require());
		return articleRepository.save(article);
	}

	public Article get(Long id) {
		return articleRepository.findById(id)
				.orElseThrow(() -> new ContentNotFoundException("Article not found: " + id));
	}

	public Long ownerId(Long id) {
		return get(id).getOwner().getId();
	}

	public Page<Article> all(Pageable pageable) {
		return articleRepository.findAll(pageable);
	}

	public Page<Article> byAuthor(String author, Pageable pageable) {
		return articleRepository.findByAuthor(author, pageable);
	}

	@Transactional
	public Article update(Long id, Article changes) {
		Article article = get(id);
		requireOwner(article.getOwner());
		article.setTitle(changes.getTitle());
		article.setText(changes.getText());
		article.setAuthor(changes.getAuthor());
		article.setPublishedAt(changes.getPublishedAt());
		return articleRepository.save(article);
	}

	@Transactional
	public void delete(Long id) {
		Article article = get(id);
		requireOwner(article.getOwner());
		articleRepository.delete(article);
		commentRemoval.deleteForContentAfterCommit(id, ContentType.ARTICLE);
	}

	private void requireOwner(UserAccount owner) {
		if (owner == null || !owner.getId().equals(currentUser.require().getId())) {
			throw new ContentAccessDeniedException("You can change only your own content");
		}
	}

}
