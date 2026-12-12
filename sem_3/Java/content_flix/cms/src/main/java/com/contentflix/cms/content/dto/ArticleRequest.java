package com.contentflix.cms.content.dto;

import java.time.LocalDate;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import com.contentflix.cms.content.entity.Article;

public record ArticleRequest(
		@NotBlank @Size(max = 300) String title,
		@NotBlank String text,
		@NotBlank @Size(max = 200) String author,
		@NotNull LocalDate publishedAt
) {

	public Article toEntity() {
		return new Article(title, text, author, publishedAt);
	}

}
