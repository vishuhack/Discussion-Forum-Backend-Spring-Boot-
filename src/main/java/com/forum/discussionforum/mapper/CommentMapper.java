package com.forum.discussionforum.mapper;

import com.forum.discussionforum.dto.AnswerSummaryResponse;
import com.forum.discussionforum.dto.CommentSummaryResponse;
import com.forum.discussionforum.dto.CommentCreateRequest;
import com.forum.discussionforum.dto.CommentResponse;
import com.forum.discussionforum.dto.CommentUpdateRequest;
import com.forum.discussionforum.dto.PostSummaryResponse;
import com.forum.discussionforum.entity.Answer;
import com.forum.discussionforum.entity.Comment;
import com.forum.discussionforum.entity.Post;
import com.forum.discussionforum.entity.User;
import org.springframework.stereotype.Component;

@Component
public class CommentMapper {

    private final UserMapper userMapper;
    private final PostMapper postMapper;
    private final AnswerMapper answerMapper;

    public CommentMapper(UserMapper userMapper, PostMapper postMapper, AnswerMapper answerMapper) {
        this.userMapper = userMapper;
        this.postMapper = postMapper;
        this.answerMapper = answerMapper;
    }

    public Comment toPostComment(CommentCreateRequest request, User author, Post post, Comment parentComment) {
        Comment comment = new Comment();
        comment.setContent(request.getContent().trim());
        comment.setVoteCount(0);
        comment.setAuthor(author);
        comment.setPost(post);
        comment.setParentComment(parentComment);
        return comment;
    }

    public Comment toAnswerComment(
            CommentCreateRequest request,
            User author,
            Answer answer,
            Comment parentComment
    ) {
        Comment comment = new Comment();
        comment.setContent(request.getContent().trim());
        comment.setVoteCount(0);
        comment.setAuthor(author);
        comment.setAnswer(answer);
        comment.setParentComment(parentComment);
        return comment;
    }

    public void updateEntity(Comment comment, CommentUpdateRequest request) {
        comment.setContent(request.getContent().trim());
    }

    public CommentResponse toResponse(Comment comment) {
        CommentSummaryResponse parentComment = comment.getParentComment() != null
                ? CommentSummaryResponse.builder()
                .id(comment.getParentComment().getId())
                .content(comment.getParentComment().getContent())
                .build()
                : null;
        PostSummaryResponse post = postMapper.toSummaryResponse(comment.getPost());
        AnswerSummaryResponse answer = answerMapper.toSummaryResponse(comment.getAnswer());

        return CommentResponse.builder()
                .id(comment.getId())
                .content(comment.getContent())
                .voteCount(comment.getVoteCount())
                .createdAt(comment.getCreatedAt())
                .updatedAt(comment.getUpdatedAt())
                .author(userMapper.toResponse(comment.getAuthor()))
                .parentComment(parentComment)
                .post(post)
                .answer(answer)
                .build();
    }
}
