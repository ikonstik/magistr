package com.contentflix.cms.content.controller;

import jakarta.validation.Valid;

import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.contentflix.cms.common.PageResponse;
import com.contentflix.cms.common.Pages;
import com.contentflix.cms.content.dto.ArticleRequest;
import com.contentflix.cms.content.dto.ArticleResponse;
import com.contentflix.cms.content.service.ArticleService;

@RestController
@RequestMapping("/api/articles")
public class ArticleController {

	private final ArticleService articleService;

	public ArticleController(ArticleService articleService) {
		this.articleService = articleService;
	}

	@PostMapping
	@ResponseStatus(HttpStatus.CREATED)
	public ArticleResponse create(@Valid @RequestBody ArticleRequest request) {
		return ArticleResponse.from(articleService.create(request.toEntity()));
	}

	@GetMapping("/{id}")
	public ArticleResponse get(@PathVariable Long id) {
		return ArticleResponse.from(articleService.get(id));
	}

	@GetMapping
	public PageResponse<ArticleResponse> all(
			@RequestParam(required = false) String author,
			@RequestParam(defaultValue = "0") int page,
			@RequestParam(defaultValue = "20") int size) {
		Pageable pageable = Pages.of(page, size, Sort.by("id"));
		if (author == null || author.isBlank()) {
			return Pages.map(articleService.all(pageable), ArticleResponse::from);
		}
		return Pages.map(articleService.byAuthor(author, pageable), ArticleResponse::from);
	}

	@PutMapping("/{id}")
	public ArticleResponse update(@PathVariable Long id, @Valid @RequestBody ArticleRequest request) {
		return ArticleResponse.from(articleService.update(id, request.toEntity()));
	}

	@DeleteMapping("/{id}")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void delete(@PathVariable Long id) {
		articleService.delete(id);
	}

}
