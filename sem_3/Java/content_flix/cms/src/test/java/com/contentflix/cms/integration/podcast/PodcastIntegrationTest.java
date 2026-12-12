package com.contentflix.cms.integration.podcast;

import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MvcResult;

import com.contentflix.cms.integration.IntegrationTestSupport;
import com.jayway.jsonpath.JsonPath;

import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class PodcastIntegrationTest extends IntegrationTestSupport {

	@DynamicPropertySource
	static void containers(DynamicPropertyRegistry registry) {
		registerContainers(registry);
	}

	@Test
	void podcastEpisodeCanBeAddedByOwner() throws Exception {
		String name = name();
		register(name);
		String token = login(name);

		MvcResult created = mockMvc.perform(post("/api/podcasts")
						.header("Authorization", bearer(token))
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{"title":"Подкаст","audioUrl":"https://example.com/audio.mp3","author":"Подкастер"}
								"""))
				.andExpect(status().isCreated())
				.andReturn();
		int id = JsonPath.read(created.getResponse().getContentAsString(), "$.id");

		mockMvc.perform(post("/api/podcasts/" + id + "/episodes")
						.header("Authorization", bearer(token))
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{"title":"Вступление","url":"https://example.com/audio-1.mp3","episodeNumber":1}
								"""))
				.andExpect(status().isCreated());
		mockMvc.perform(get("/api/podcasts/" + id + "/episodes"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.content[0].title").value("Вступление"));
		mockMvc.perform(get("/api/podcasts/" + id))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.audioUrl").value("https://example.com/audio.mp3"));
	}

}
