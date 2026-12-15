package com.contentflix.cms.comment;

import java.util.Collection;
import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface ReplyRepository extends MongoRepository<Reply, String> {

	Page<Reply> findByCommentId(String commentId, Pageable pageable);

	List<Reply> findByCommentIdOrderByCreatedAtAsc(String commentId);

	void deleteByCommentId(String commentId);

	void deleteByCommentIdIn(Collection<String> commentIds);

}
