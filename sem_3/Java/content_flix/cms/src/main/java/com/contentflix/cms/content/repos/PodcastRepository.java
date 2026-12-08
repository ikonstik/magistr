package com.contentflix.cms.content.repos;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.contentflix.cms.content.entity.Podcast;

public interface PodcastRepository extends JpaRepository<Podcast, Long> {

	List<Podcast> findByAuthor(String author);

}
