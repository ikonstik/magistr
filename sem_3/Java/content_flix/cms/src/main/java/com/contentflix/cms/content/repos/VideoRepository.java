package com.contentflix.cms.content.repos;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import com.contentflix.cms.content.entity.Video;

public interface VideoRepository extends JpaRepository<Video, Long> {

	Page<Video> findByAuthor(String author, Pageable pageable);

}
