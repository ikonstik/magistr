package com.contentflix.cms.integration;

import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.ApplicationContextInitializer;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.core.env.MapPropertySource;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import com.jayway.jsonpath.JsonPath;

import org.testcontainers.containers.GenericContainer;
import org.testcontainers.mongodb.MongoDBContainer;
import org.testcontainers.postgresql.PostgreSQLContainer;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(properties = {
		"server.port=8080",
		"management.server.port=8080",
		"cms.jwt.secret=test-secret-key-must-be-32-bytes",
		"cms.auth.rate-limit.requests=1000"
})
@AutoConfigureMockMvc
@ContextConfiguration(initializers = IntegrationTestSupport.ContainerInitializer.class)
public abstract class IntegrationTestSupport {

	static class ContainerInitializer implements ApplicationContextInitializer<ConfigurableApplicationContext> {

		@Override
		public void initialize(ConfigurableApplicationContext context) {
			String mongoUri = mongo.getReplicaSetUrl();
			Map<String, Object> properties = Map.of(
					"spring.datasource.url", postgres.getJdbcUrl(),
					"spring.datasource.username", postgres.getUsername(),
					"spring.datasource.password", postgres.getPassword(),
					"spring.data.mongodb.uri", mongoUri,
					"spring.mongodb.uri", mongoUri,
					"cms.jwt.secret", "test-secret-key-must-be-32-bytes",
					"cms.auth.rate-limit.requests", "1000",
					"spring.data.redis.host", redis.getHost(),
					"spring.data.redis.port", String.valueOf(redis.getMappedPort(6379)));
			context.getEnvironment().getPropertySources().addFirst(new MapPropertySource("testcontainers", properties));
		}

	}

	static PostgreSQLContainer postgres = new PostgreSQLContainer("postgres:16");

	static MongoDBContainer mongo = new MongoDBContainer("mongo:7");

	static GenericContainer<?> redis = new GenericContainer<>("redis:7-alpine").withExposedPorts(6379);

	static {
		postgres.start();
		mongo.start();
		redis.start();
	}

	public static void registerContainers(DynamicPropertyRegistry registry) {
		registry.add("spring.datasource.url", postgres::getJdbcUrl);
		registry.add("spring.datasource.username", postgres::getUsername);
		registry.add("spring.datasource.password", postgres::getPassword);
		registry.add("spring.data.mongodb.uri", mongo::getReplicaSetUrl);
		registry.add("spring.mongodb.uri", mongo::getReplicaSetUrl);
		registry.add("cms.jwt.secret", () -> "test-secret-key-must-be-32-bytes");
		registry.add("cms.auth.rate-limit.requests", () -> "1000");
		registry.add("spring.data.redis.host", redis::getHost);
		registry.add("spring.data.redis.port", () -> String.valueOf(redis.getMappedPort(6379)));
	}

	@Autowired
	protected MockMvc mockMvc;

	protected void register(String username) throws Exception {
		mockMvc.perform(post("/api/auth/register")
						.contentType(MediaType.APPLICATION_JSON)
						.content(userJson(username, username + "@example.com")))
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.role").value("USER"));
	}

	protected String login(String username) throws Exception {
		MvcResult result = mockMvc.perform(post("/api/auth/login")
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{"username":"%s","password":"password1"}
								""".formatted(username)))
				.andExpect(status().isOk())
				.andReturn();
		return JsonPath.read(result.getResponse().getContentAsString(), "$.token");
	}

	protected int createArticle(String token) throws Exception {
		MvcResult result = mockMvc.perform(post("/api/articles")
						.header("Authorization", bearer(token))
						.contentType(MediaType.APPLICATION_JSON)
						.content(articleJson("Статья")))
				.andExpect(status().isCreated())
				.andReturn();
		return JsonPath.read(result.getResponse().getContentAsString(), "$.id");
	}

	protected double prometheusValue(String metric) throws Exception {
		String body = mockMvc.perform(get("/actuator/prometheus"))
				.andExpect(status().isOk())
				.andReturn()
				.getResponse()
				.getContentAsString();
		for (String line : body.split("\n")) {
			if (line.startsWith(metric + " ") || line.startsWith(metric + "{")) {
				return Double.parseDouble(line.substring(line.lastIndexOf(' ') + 1).trim());
			}
		}
		return 0;
	}

	protected String userJson(String username, String email) {
		return """
				{"username":"%s","email":"%s","password":"password1"}
				""".formatted(username, email);
	}

	protected String articleJson(String title) {
		return articleJson(title, "Анна");
	}

	protected String articleJson(String title, String author) {
		return """
				{"title":"%s","text":"Текст статьи","author":"%s","publishedAt":"2026-11-28"}
				""".formatted(title, author);
	}

	protected String bearer(String token) {
		return "Bearer " + token;
	}

	protected String name() {
		return "user" + java.util.UUID.randomUUID().toString().replace("-", "").substring(0, 12);
	}

}
