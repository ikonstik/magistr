package com.contentflix.cms.integration.comment;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MvcResult;

import com.contentflix.cms.comment.CommentRepository;
import com.contentflix.cms.comment.ContentType;
import com.contentflix.cms.comment.ReplyRepository;
import com.contentflix.cms.integration.IntegrationTestSupport;
import com.jayway.jsonpath.JsonPath;

import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;

import static org.hamcrest.Matchers.greaterThanOrEqualTo;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class CommentIntegrationTest extends IntegrationTestSupport {

	@Autowired
	private CommentRepository comments;

	@Autowired
	private ReplyRepository replies;

	@DynamicPropertySource
	static void containers(DynamicPropertyRegistry registry) {
		registerContainers(registry);
	}

	@Test
	void commentReplyAndDelete() throws Exception {
		String author = name();
		String owner = name();
		String stranger = name();
		register(author);
		register(owner);
		register(stranger);
		int articleId = createArticle(login(owner));
		String authorToken = login(author);

		MvcResult created = mockMvc.perform(post("/api/comments")
						.header("Authorization", bearer(authorToken))
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{"contentId":%d,"contentType":"ARTICLE","text":"Интересно"}
								""".formatted(articleId)))
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.authorUsername").value(author))
				.andReturn();
		String commentId = JsonPath.read(created.getResponse().getContentAsString(), "$.id");

		mockMvc.perform(get("/api/comments")
						.param("contentId", String.valueOf(articleId))
						.param("contentType", "ARTICLE"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.content", hasSize(greaterThanOrEqualTo(1))));
		mockMvc.perform(post("/api/comments/" + commentId + "/replies")
						.header("Authorization", bearer(login(owner)))
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{"text":"Согласен"}
								"""))
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.text").value("Согласен"));
		mockMvc.perform(get("/api/comments/" + commentId + "/replies"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.content[0].text").value("Согласен"))
				.andExpect(jsonPath("$.totalElements").value(1));
		mockMvc.perform(post("/api/comments")
						.header("Authorization", bearer(authorToken))
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{"contentId":999999,"contentType":"VIDEO","text":"Нет такого"}
								"""))
				.andExpect(status().isNotFound());
		mockMvc.perform(delete("/api/comments/" + commentId).header("Authorization", bearer(login(stranger))))
				.andExpect(status().isForbidden());
		mockMvc.perform(delete("/api/comments/" + commentId).header("Authorization", bearer(authorToken)))
				.andExpect(status().isNoContent());
	}

	@Test
	void contentOwnerCanDeleteComment() throws Exception {
		String author = name();
		String owner = name();
		register(author);
		register(owner);
		int articleId = createArticle(login(owner));

		MvcResult created = mockMvc.perform(post("/api/comments")
						.header("Authorization", bearer(login(author)))
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{"contentId":%d,"contentType":"ARTICLE","text":"Комментарий"}
								""".formatted(articleId)))
				.andExpect(status().isCreated())
				.andReturn();
		String commentId = JsonPath.read(created.getResponse().getContentAsString(), "$.id");

		mockMvc.perform(delete("/api/comments/" + commentId).header("Authorization", bearer(login(owner))))
				.andExpect(status().isNoContent());
	}

	@Test
	void deletingArticleRemovesItsCommentsAndReplies() throws Exception {
		String author = name();
		String owner = name();
		register(author);
		register(owner);
		int articleId = createArticle(login(owner));
		String authorToken = login(author);

		MvcResult created = mockMvc.perform(post("/api/comments")
						.header("Authorization", bearer(authorToken))
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{"contentId":%d,"contentType":"ARTICLE","text":"Интересно"}
								""".formatted(articleId)))
				.andExpect(status().isCreated())
				.andReturn();
		String commentId = JsonPath.read(created.getResponse().getContentAsString(), "$.id");
		mockMvc.perform(post("/api/comments/" + commentId + "/replies")
						.header("Authorization", bearer(authorToken))
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{"text":"Согласен"}
								"""))
				.andExpect(status().isCreated());
		assertFalse(comments.findByContentIdAndContentType((long) articleId, ContentType.ARTICLE).isEmpty());
		assertFalse(replies.findByCommentIdOrderByCreatedAtAsc(commentId).isEmpty());

		mockMvc.perform(delete("/api/articles/" + articleId).header("Authorization", bearer(login(owner))))
				.andExpect(status().isNoContent());

		assertTrue(comments.findByContentIdAndContentType((long) articleId, ContentType.ARTICLE).isEmpty());
		assertTrue(replies.findByCommentIdOrderByCreatedAtAsc(commentId).isEmpty());
		mockMvc.perform(get("/api/comments")
						.param("contentId", String.valueOf(articleId))
						.param("contentType", "ARTICLE"))
				.andExpect(status().isNotFound());
	}

}
