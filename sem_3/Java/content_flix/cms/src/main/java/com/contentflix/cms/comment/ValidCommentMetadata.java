package com.contentflix.cms.comment;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

@Target({ElementType.FIELD, ElementType.PARAMETER, ElementType.RECORD_COMPONENT, ElementType.TYPE_USE})
@Retention(RetentionPolicy.RUNTIME)
@Constraint(validatedBy = CommentMetadataValidator.class)
public @interface ValidCommentMetadata {

	String message() default "is invalid";

	Class<?>[] groups() default {};

	Class<? extends Payload>[] payload() default {};

}
