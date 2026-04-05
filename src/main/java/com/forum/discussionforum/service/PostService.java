package com.forum.discussionforum.service;

import com.forum.discussionforum.dto.PostCreateRequest;
import com.forum.discussionforum.dto.PostResponse;
import com.forum.discussionforum.dto.PostUpdateRequest;
import com.forum.discussionforum.payload.PagedResponse;

public interface PostService {

    PostResponse createPost(PostCreateRequest request);

    PostResponse updatePost(Long postId, PostUpdateRequest request);

    void deletePost(Long postId);

    PostResponse getPostById(Long postId);

    PagedResponse<PostResponse> getAllPosts(int page, int size, String sortBy, String sortDir);

    PagedResponse<PostResponse> searchPosts(
            String keyword,
            int page,
            int size,
            String sortBy,
            String sortDir
    );

    PostResponse votePost(Long postId, int voteChange);
}
