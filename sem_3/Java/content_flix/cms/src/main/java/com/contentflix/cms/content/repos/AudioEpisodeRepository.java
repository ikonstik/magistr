package com.contentflix.cms.content.repos;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import com.contentflix.cms.content.entity.AudioEpisode;

public interface AudioEpisodeRepository extends JpaRepository<AudioEpisode, Long> {

	Page<AudioEpisode> findByPodcastId(Long podcastId, Pageable pageable);

}
