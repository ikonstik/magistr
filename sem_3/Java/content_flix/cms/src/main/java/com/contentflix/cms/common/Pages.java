package com.contentflix.cms.common;

import java.util.function.Function;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

public final class Pages {

	public static final int DEFAULT_SIZE = 20;
	public static final int MAX_SIZE = 100;

	private Pages() {
	}

	public static Pageable of(int page, int size, Sort sort) {
		if (page < 0) {
			throw new InvalidPageRequestException("page: must be greater than or equal to 0");
		}
		if (size < 1 || size > MAX_SIZE) {
			throw new InvalidPageRequestException("size: must be between 1 and " + MAX_SIZE);
		}
		return PageRequest.of(page, size, sort);
	}

	public static <E, D> PageResponse<D> map(Page<E> page, Function<E, D> mapper) {
		return new PageResponse<>(
				page.getContent().stream().map(mapper).toList(),
				page.getNumber(),
				page.getSize(),
				page.getTotalElements(),
				page.getTotalPages());
	}

}
