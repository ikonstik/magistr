package com.contentflix.cms.integration.auth;

import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;

import com.contentflix.cms.integration.IntegrationTestSupport;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class AuthIntegrationTest extends IntegrationTestSupport {

	@DynamicPropertySource
	static void containers(DynamicPropertyRegistry registry) {
		registerContainers(registry);
	}

	@Test
	void registerLoginAndRejectDuplicate() throws Exception {
		String name = name();
		register(name);
		mockMvc.perform(post("/api/auth/register")
						.contentType(MediaType.APPLICATION_JSON)
						.content(userJson(name, name + "@example.com")))
				.andExpect(status().isConflict());
		mockMvc.perform(post("/api/auth/login")
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{"username":"%s","password":"wrong-pass"}
								""".formatted(name)))
				.andExpect(status().isUnauthorized());
		mockMvc.perform(post("/api/auth/register")
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{"username":"%s","email":"%s","password":"short"}
								""".formatted(name(), name() + "@example.com")))
				.andExpect(status().isBadRequest());
	}

	@Test
	void logoutMakesTokenUnusable() throws Exception {
		String name = name();
		register(name);
		String token = login(name);
		mockMvc.perform(post("/api/auth/logout").header("Authorization", bearer(token)))
				.andExpect(status().isNoContent());
		mockMvc.perform(post("/api/articles")
						.header("Authorization", bearer(token))
						.contentType(MediaType.APPLICATION_JSON)
						.content(articleJson("После выхода")))
				.andExpect(status().isUnauthorized());
	}

}
