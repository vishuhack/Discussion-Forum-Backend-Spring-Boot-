package com.forum.discussionforum.service;

import com.forum.discussionforum.dto.CommentCreateRequest;
import com.forum.discussionforum.dto.CommentResponse;
import com.forum.discussionforum.dto.CommentUpdateRequest;
import com.forum.discussionforum.payload.PagedResponse;

public interface CommentService {

    CommentResponse addCommentToPost(Long postId, CommentCreateRequest request);

    CommentResponse addCommentToAnswer(Long answerId, CommentCreateRequest request);

    CommentResponse updateComment(Long commentId, CommentUpdateRequest request);

    void deleteComment(Long commentId);

    PagedResponse<CommentResponse> getCommentsByPostId(
            Long postId,
            int page,
            int size,
            String sortBy,
            String sortDir
    );

    PagedResponse<CommentResponse> getCommentsByAnswerId(
            Long answerId,
            int page,
            int size,
            String sortBy,
            String sortDir
    );

    PagedResponse<CommentResponse> getRepliesByCommentId(
            Long commentId,
            int page,
            int size,
            String sortBy,
            String sortDir
    );

    CommentResponse voteComment(Long commentId, int voteChange);
}
