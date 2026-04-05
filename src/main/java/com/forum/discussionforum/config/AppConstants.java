package com.forum.discussionforum.config;

import java.util.Set;

public final class AppConstants {

    public static final String DEFAULT_PAGE_NUMBER = "0";
    public static final String DEFAULT_PAGE_SIZE = "10";
    public static final String DEFAULT_SORT_DIRECTION = "asc";
    public static final int MAX_PAGE_SIZE = 100;
    public static final String DEFAULT_USER_SORT_BY = "createdAt";
    public static final String DEFAULT_POST_SORT_BY = "createdAt";
    public static final String DEFAULT_ANSWER_SORT_BY = "createdAt";
    public static final String DEFAULT_COMMENT_SORT_BY = "createdAt";
    public static final Set<String> USER_SORT_FIELDS = Set.of("id", "username", "email", "createdAt");
    public static final Set<String> POST_SORT_FIELDS = Set.of("id", "title", "content", "voteCount", "createdAt", "updatedAt");
    public static final Set<String> ANSWER_SORT_FIELDS = Set.of("id", "content", "voteCount", "createdAt", "updatedAt");
    public static final Set<String> COMMENT_SORT_FIELDS = Set.of("id", "content", "voteCount", "createdAt", "updatedAt");

    private AppConstants() {
    }
}
