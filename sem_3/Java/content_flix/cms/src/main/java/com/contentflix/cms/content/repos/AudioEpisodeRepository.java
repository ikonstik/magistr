package com.contentflix.cms.content.repos;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.contentflix.cms.content.entity.AudioEpisode;

public interface AudioEpisodeRepository extends JpaRepository<AudioEpisode, Long> {

	List<AudioEpisode> findByPodcastIdOrderByEpisodeNumberAsc(Long podcastId);

}
