package com.forum.discussionforum.service;

import com.forum.discussionforum.dto.AnswerCreateRequest;
import com.forum.discussionforum.dto.AnswerResponse;
import com.forum.discussionforum.dto.AnswerUpdateRequest;
import com.forum.discussionforum.payload.PagedResponse;

public interface AnswerService {

    AnswerResponse addAnswer(Long postId, AnswerCreateRequest request);

    AnswerResponse updateAnswer(Long answerId, AnswerUpdateRequest request);

    void deleteAnswer(Long answerId);

    PagedResponse<AnswerResponse> getAnswersByPostId(
            Long postId,
            int page,
            int size,
            String sortBy,
            String sortDir
    );

    AnswerResponse voteAnswer(Long answerId, int voteChange);
}
