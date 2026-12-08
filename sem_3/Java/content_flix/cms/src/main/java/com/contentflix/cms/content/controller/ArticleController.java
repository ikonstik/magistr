package com.contentflix.cms.content.controller;

import java.util.List;

import jakarta.validation.Valid;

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

import com.contentflix.cms.content.entity.Article;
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
	public Article create(@Valid @RequestBody Article article) {
		return articleService.create(article);
	}

	@GetMapping("/{id}")
	public Article get(@PathVariable Long id) {
		return articleService.get(id);
	}

	@GetMapping
	public List<Article> all(@RequestParam(required = false) String author) {
		if (author == null || author.isBlank()) {
			return articleService.all();
		}
		return articleService.byAuthor(author);
	}

	@PutMapping("/{id}")
	public Article update(@PathVariable Long id, @Valid @RequestBody Article article) {
		return articleService.update(id, article);
	}

	@DeleteMapping("/{id}")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void delete(@PathVariable Long id) {
		articleService.delete(id);
	}

}
