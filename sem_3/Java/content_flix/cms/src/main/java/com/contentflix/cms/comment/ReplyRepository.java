package com.contentflix.cms.comment;

import java.util.Collection;
import java.util.List;

import org.springframework.data.mongodb.repository.MongoRepository;

public interface ReplyRepository extends MongoRepository<Reply, String> {

	List<Reply> findByCommentIdOrderByCreatedAtAsc(String commentId);

	List<Reply> findByCommentIdInOrderByCreatedAtAsc(Collection<String> commentIds);

	void deleteByCommentId(String commentId);

	void deleteByCommentIdIn(Collection<String> commentIds);

}
