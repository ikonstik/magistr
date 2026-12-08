package com.contentflix.cms.comment;

import java.util.List;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/comments")
public class CommentController {

	private final CommentService commentService;

	public CommentController(CommentService commentService) {
		this.commentService = commentService;
	}

	@PostMapping
	@ResponseStatus(HttpStatus.CREATED)
	public Comment create(@Valid @RequestBody CommentRequest request) {
		return commentService.create(request);
	}

	@GetMapping
	public List<Comment> byContent(
			@RequestParam Long contentId,
			@RequestParam ContentType contentType) {
		return commentService.byContent(contentId, contentType);
	}

	@PostMapping("/{id}/replies")
	@ResponseStatus(HttpStatus.CREATED)
	public Comment addReply(@PathVariable String id, @Valid @RequestBody ReplyRequest request) {
		return commentService.addReply(id, request);
	}

	@DeleteMapping("/{id}")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void delete(@PathVariable String id) {
		commentService.delete(id);
	}

}
