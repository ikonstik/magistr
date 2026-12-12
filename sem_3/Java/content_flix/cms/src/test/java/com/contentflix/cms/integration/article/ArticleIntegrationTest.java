package com.contentflix.cms.integration.article;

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

class ArticleIntegrationTest extends IntegrationTestSupport {

	@DynamicPropertySource
	static void containers(DynamicPropertyRegistry registry) {
		registerContainers(registry);
	}

	@Test
	void articleIsReadableWithoutTokenAndChangeableByOwner() throws Exception {
		String name = name();
		register(name);
		String token = login(name);
		String author = "author-" + name;

		MvcResult created = mockMvc.perform(post("/api/articles")
						.header("Authorization", bearer(token))
						.contentType(MediaType.APPLICATION_JSON)
						.content(articleJson("Заметка", author)))
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.title").value("Заметка"))
				.andExpect(jsonPath("$.author").value(author))
				.andReturn();
		int id = JsonPath.read(created.getResponse().getContentAsString(), "$.id");

		mockMvc.perform(get("/api/articles/" + id))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.text").value("Текст статьи"));
		mockMvc.perform(get("/api/articles").param("author", author))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.content", hasSize(1)))
				.andExpect(jsonPath("$.page").value(0))
				.andExpect(jsonPath("$.totalElements").value(1));
		mockMvc.perform(post("/api/articles")
						.contentType(MediaType.APPLICATION_JSON)
						.content(articleJson("Без токена")))
				.andExpect(status().isUnauthorized());
		mockMvc.perform(get("/api/articles/999999"))
				.andExpect(status().isNotFound());

		mockMvc.perform(put("/api/articles/" + id)
						.header("Authorization", bearer(token))
						.contentType(MediaType.APPLICATION_JSON)
						.content(articleJson("Новое название", author)))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.title").value("Новое название"));
		mockMvc.perform(delete("/api/articles/" + id).header("Authorization", bearer(token)))
				.andExpect(status().isNoContent());
		mockMvc.perform(get("/api/articles/" + id))
				.andExpect(status().isNotFound());
	}

	@Test
	void otherUserCannotChangeArticle() throws Exception {
		String owner = name();
		String other = name();
		register(owner);
		register(other);
		int id = createArticle(login(owner));

		mockMvc.perform(put("/api/articles/" + id)
						.header("Authorization", bearer(login(other)))
						.contentType(MediaType.APPLICATION_JSON)
						.content(articleJson("Чужое")))
				.andExpect(status().isForbidden());
		mockMvc.perform(delete("/api/articles/" + id).header("Authorization", bearer(login(other))))
				.andExpect(status().isForbidden());
	}

}
