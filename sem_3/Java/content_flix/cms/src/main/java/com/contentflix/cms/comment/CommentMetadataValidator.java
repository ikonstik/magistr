package com.contentflix.cms.comment;

import java.util.Map;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

public class CommentMetadataValidator implements ConstraintValidator<ValidCommentMetadata, Map<String, Object>> {

	@Override
	public boolean isValid(Map<String, Object> value, ConstraintValidatorContext context) {
		String error = CommentMetadata.error(value);
		if (error == null) {
			return true;
		}
		context.disableDefaultConstraintViolation();
		context.buildConstraintViolationWithTemplate(error).addConstraintViolation();
		return false;
	}

}
