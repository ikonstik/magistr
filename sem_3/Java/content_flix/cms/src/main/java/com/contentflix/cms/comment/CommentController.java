package com.contentflix.cms.comment;

import jakarta.validation.Valid;

import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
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

import com.contentflix.cms.common.PageResponse;
import com.contentflix.cms.common.Pages;

@RestController
@RequestMapping("/api/comments")
public class CommentController {

	private final CommentService commentService;

	public CommentController(CommentService commentService) {
		this.commentService = commentService;
	}

	@PostMapping
	@ResponseStatus(HttpStatus.CREATED)
	public CommentResponse create(@Valid @RequestBody CommentRequest request) {
		return CommentResponse.from(commentService.create(request));
	}

	@GetMapping
	public PageResponse<CommentResponse> byContent(
			@RequestParam Long contentId,
			@RequestParam ContentType contentType,
			@RequestParam(defaultValue = "0") int page,
			@RequestParam(defaultValue = "20") int size) {
		Pageable pageable = Pages.of(page, size, Sort.by("createdAt"));
		return Pages.map(commentService.byContent(contentId, contentType, pageable), CommentResponse::from);
	}

	@GetMapping("/{id}/replies")
	public PageResponse<ReplyResponse> replies(
			@PathVariable String id,
			@RequestParam(defaultValue = "0") int page,
			@RequestParam(defaultValue = "20") int size) {
		Pageable pageable = Pages.of(page, size, Sort.by("createdAt"));
		return Pages.map(commentService.replies(id, pageable), ReplyResponse::from);
	}

	@PostMapping("/{id}/replies")
	@ResponseStatus(HttpStatus.CREATED)
	public ReplyResponse addReply(@PathVariable String id, @Valid @RequestBody ReplyRequest request) {
		return ReplyResponse.from(commentService.addReply(id, request));
	}

	@DeleteMapping("/{id}")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void delete(@PathVariable String id) {
		commentService.delete(id);
	}

}
