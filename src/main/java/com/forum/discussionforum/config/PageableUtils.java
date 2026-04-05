package com.forum.discussionforum.config;

import com.forum.discussionforum.exception.BadRequestException;
import java.util.Set;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.util.StringUtils;

public final class PageableUtils {

    private PageableUtils() {
    }

    public static Pageable buildPageable(
            int page,
            int size,
            String sortBy,
            String sortDir,
            Set<String> allowedSortFields
    ) {
        if (page < 0) {
            throw new BadRequestException("Page number must be 0 or greater.");
        }

        if (size <= 0) {
            throw new BadRequestException("Page size must be greater than 0.");
        }

        if (size > AppConstants.MAX_PAGE_SIZE) {
            throw new BadRequestException("Page size must not exceed " + AppConstants.MAX_PAGE_SIZE + ".");
        }

        if (!StringUtils.hasText(sortBy)) {
            throw new BadRequestException("sortBy must not be blank.");
        }

        String trimmedSortBy = sortBy.trim();

        if (allowedSortFields == null || allowedSortFields.isEmpty()) {
            throw new BadRequestException("Allowed sort fields must be configured.");
        }

        if (!allowedSortFields.contains(trimmedSortBy)) {
            throw new BadRequestException(
                    "Invalid sortBy value. Allowed values: " + String.join(", ", allowedSortFields) + "."
            );
        }

        Sort.Direction direction;
        if ("asc".equalsIgnoreCase(sortDir)) {
            direction = Sort.Direction.ASC;
        } else if ("desc".equalsIgnoreCase(sortDir)) {
            direction = Sort.Direction.DESC;
        } else {
            throw new BadRequestException("sortDir must be either 'asc' or 'desc'.");
        }

        return PageRequest.of(page, size, Sort.by(direction, trimmedSortBy));
    }
}
