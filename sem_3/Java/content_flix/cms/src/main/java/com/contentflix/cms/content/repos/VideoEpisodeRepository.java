package com.contentflix.cms.content.repos;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import com.contentflix.cms.content.entity.VideoEpisode;

public interface VideoEpisodeRepository extends JpaRepository<VideoEpisode, Long> {

	Page<VideoEpisode> findByVideoId(Long videoId, Pageable pageable);

}
