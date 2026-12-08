package com.contentflix.cms.content.repos;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.contentflix.cms.content.entity.VideoEpisode;

public interface VideoEpisodeRepository extends JpaRepository<VideoEpisode, Long> {

	List<VideoEpisode> findByVideoIdOrderByEpisodeNumberAsc(Long videoId);

}
