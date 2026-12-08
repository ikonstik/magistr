package com.contentflix.cms.integration.actuator;

import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;

import com.contentflix.cms.integration.IntegrationTestSupport;

import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class ActuatorIntegrationTest extends IntegrationTestSupport {

	@DynamicPropertySource
	static void containers(DynamicPropertyRegistry registry) {
		registerContainers(registry);
	}

	@Test
	void healthAndPrometheusCounter() throws Exception {
		String name = name();
		register(name);
		int articleId = createArticle(login(name));
		double before = prometheusValue("comments_created_total");

		mockMvc.perform(post("/api/comments")
						.header("Authorization", bearer(login(name)))
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{"contentId":%d,"contentType":"ARTICLE","text":"Для метрики"}
								""".formatted(articleId)))
				.andExpect(status().isCreated());

		mockMvc.perform(get("/actuator/health"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.status").value("UP"));
		mockMvc.perform(get("/actuator/prometheus"))
				.andExpect(status().isOk());
		assertEquals(before + 1, prometheusValue("comments_created_total"));
	}

}
