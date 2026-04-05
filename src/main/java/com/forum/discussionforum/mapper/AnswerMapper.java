package com.forum.discussionforum.mapper;

import com.forum.discussionforum.dto.AnswerCreateRequest;
import com.forum.discussionforum.dto.AnswerResponse;
import com.forum.discussionforum.dto.AnswerSummaryResponse;
import com.forum.discussionforum.dto.AnswerUpdateRequest;
import com.forum.discussionforum.entity.Answer;
import com.forum.discussionforum.entity.Post;
import com.forum.discussionforum.entity.User;
import org.springframework.stereotype.Component;

@Component
public class AnswerMapper {

    private final UserMapper userMapper;
    private final PostMapper postMapper;

    public AnswerMapper(UserMapper userMapper, PostMapper postMapper) {
        this.userMapper = userMapper;
        this.postMapper = postMapper;
    }

    public Answer toEntity(AnswerCreateRequest request, User author, Post post) {
        Answer answer = new Answer();
        answer.setContent(request.getContent().trim());
        answer.setVoteCount(0);
        answer.setAuthor(author);
        answer.setPost(post);
        return answer;
    }

    public void updateEntity(Answer answer, AnswerUpdateRequest request) {
        answer.setContent(request.getContent().trim());
    }

    public AnswerResponse toResponse(Answer answer) {
        return AnswerResponse.builder()
                .id(answer.getId())
                .content(answer.getContent())
                .voteCount(answer.getVoteCount())
                .createdAt(answer.getCreatedAt())
                .updatedAt(answer.getUpdatedAt())
                .author(userMapper.toResponse(answer.getAuthor()))
                .post(postMapper.toSummaryResponse(answer.getPost()))
                .build();
    }

    public AnswerSummaryResponse toSummaryResponse(Answer answer) {
        if (answer == null) {
            return null;
        }

        return AnswerSummaryResponse.builder()
                .id(answer.getId())
                .content(answer.getContent())
                .build();
    }
}
