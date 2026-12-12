package com.contentflix.cms.unit.comment;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.HashMap;
import java.util.Map;

import org.junit.jupiter.api.Test;

import com.contentflix.cms.comment.CommentMetadata;
import com.contentflix.cms.comment.InvalidCommentMetadataException;

class CommentMetadataTest {

	@Test
	void acceptsEmptyAndScalarValues() {
		assertNull(CommentMetadata.error(null));
		assertNull(CommentMetadata.error(Map.of("source", "web", "pinned", true, "score", 2)));
	}

	@Test
	void rejectsTooManyKeysNestedValuesAndUnsafeKeys() {
		Map<String, Object> tooMany = new HashMap<>();
		for (int i = 0; i < CommentMetadata.MAX_ENTRIES + 1; i++) {
			tooMany.put("key" + i, "v");
		}
		assertEquals("at most " + CommentMetadata.MAX_ENTRIES + " entries", CommentMetadata.error(tooMany));
		assertEquals("value must be text, number, or boolean", CommentMetadata.error(Map.of("source", Map.of("a", "b"))));
		assertEquals(
				"key must start with a letter and contain only letters, digits, and underscores, up to 32 characters",
				CommentMetadata.error(Map.of("$where", "1")));
		assertThrows(InvalidCommentMetadataException.class, () -> CommentMetadata.copy(Map.of("source", "x".repeat(201))));
	}

}
