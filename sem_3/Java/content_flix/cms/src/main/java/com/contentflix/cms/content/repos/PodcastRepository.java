package com.contentflix.cms.content.repos;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import com.contentflix.cms.content.entity.Podcast;

public interface PodcastRepository extends JpaRepository<Podcast, Long> {

	Page<Podcast> findByAuthor(String author, Pageable pageable);

}
