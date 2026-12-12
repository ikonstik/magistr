package com.contentflix.cms.content.dto;

import com.contentflix.cms.content.entity.Video;

public record VideoResponse(Long id, String title, String url, Integer durationSeconds, String author) {

	public static VideoResponse from(Video video) {
		return new VideoResponse(
				video.getId(),
				video.getTitle(),
				video.getUrl(),
				video.getDurationSeconds(),
				video.getAuthor());
	}

}
