package com.contentflix.cms.content.repos;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import com.contentflix.cms.content.entity.Article;

public interface ArticleRepository extends JpaRepository<Article, Long> {

	Page<Article> findByAuthor(String author, Pageable pageable);

}
