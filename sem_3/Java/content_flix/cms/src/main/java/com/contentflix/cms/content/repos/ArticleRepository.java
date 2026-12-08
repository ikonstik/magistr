package com.contentflix.cms.content.repos;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.contentflix.cms.content.entity.Article;

public interface ArticleRepository extends JpaRepository<Article, Long> {

	List<Article> findByAuthor(String author);

}
