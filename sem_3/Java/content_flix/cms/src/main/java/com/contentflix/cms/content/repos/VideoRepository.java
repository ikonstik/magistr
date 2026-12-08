package com.contentflix.cms.content.repos;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.contentflix.cms.content.entity.Video;

public interface VideoRepository extends JpaRepository<Video, Long> {

	List<Video> findByAuthor(String author);

}
