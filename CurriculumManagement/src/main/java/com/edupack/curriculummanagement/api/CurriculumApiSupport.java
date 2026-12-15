package com.edupack.curriculummanagement.api;

import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

public final class CurriculumApiSupport {

    private CurriculumApiSupport() {
    }

    public static Pageable pageable(int page, int size, String[] sort) {
        int safePage = Math.max(page, 0);
        int safeSize = size <= 0 ? 10 : size;
        String field = sort != null && sort.length > 0 && sort[0] != null && !sort[0].isBlank() ? sort[0] : "id";
        String direction = sort != null && sort.length > 1 ? sort[1] : "asc";
        Sort.Direction dir = "desc".equalsIgnoreCase(direction) ? Sort.Direction.DESC : Sort.Direction.ASC;
        return PageRequest.of(safePage, safeSize, Sort.by(dir, field));
    }
}
