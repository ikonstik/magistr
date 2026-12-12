package com.contentflix.cms.integration.video;

import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MvcResult;

import com.contentflix.cms.integration.IntegrationTestSupport;
import com.jayway.jsonpath.JsonPath;

import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;

import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class VideoIntegrationTest extends IntegrationTestSupport {

	@DynamicPropertySource
	static void containers(DynamicPropertyRegistry registry) {
		registerContainers(registry);
	}

	@Test
	void videoEpisodeCanBeAddedByOwner() throws Exception {
		String name = name();
		register(name);
		String token = login(name);
		String author = "video-" + name;

		MvcResult created = mockMvc.perform(post("/api/videos")
						.header("Authorization", bearer(token))
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{"title":"Выпуск","url":"https://example.com/video.mp4","durationSeconds":120,"author":"%s"}
								""".formatted(author)))
				.andExpect(status().isCreated())
				.andReturn();
		int id = JsonPath.read(created.getResponse().getContentAsString(), "$.id");

		mockMvc.perform(post("/api/videos/" + id + "/episodes")
						.header("Authorization", bearer(token))
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{"title":"Начало","url":"https://example.com/part1.mp4","episodeNumber":1}
								"""))
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.episodeNumber").value(1));
		mockMvc.perform(get("/api/videos/" + id + "/episodes"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.content[0].title").value("Начало"));
		mockMvc.perform(get("/api/videos").param("author", author))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.content", hasSize(1)))
				.andExpect(jsonPath("$.totalElements").value(1));
		mockMvc.perform(put("/api/videos/" + id)
						.header("Authorization", bearer(token))
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{"title":"Новый выпуск","url":"https://example.com/video.mp4","durationSeconds":90,"author":"%s"}
								""".formatted(author)))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.durationSeconds").value(90));
		mockMvc.perform(delete("/api/videos/" + id).header("Authorization", bearer(token)))
				.andExpect(status().isNoContent());
	}

}
