package com.contentflix.cms.content.dto;

import java.time.LocalDate;

import com.contentflix.cms.content.entity.Article;

public record ArticleResponse(Long id, String title, String text, String author, LocalDate publishedAt) {

	public static ArticleResponse from(Article article) {
		return new ArticleResponse(
				article.getId(),
				article.getTitle(),
				article.getText(),
				article.getAuthor(),
				article.getPublishedAt());
	}

}
