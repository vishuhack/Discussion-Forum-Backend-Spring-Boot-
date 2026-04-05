package com.forum.discussionforum.service.impl;

import com.forum.discussionforum.config.AppConstants;
import com.forum.discussionforum.config.PageableUtils;
import com.forum.discussionforum.dto.CommentCreateRequest;
import com.forum.discussionforum.dto.CommentResponse;
import com.forum.discussionforum.dto.CommentUpdateRequest;
import com.forum.discussionforum.entity.Answer;
import com.forum.discussionforum.entity.Comment;
import com.forum.discussionforum.entity.Post;
import com.forum.discussionforum.entity.User;
import com.forum.discussionforum.exception.BadRequestException;
import com.forum.discussionforum.exception.ResourceNotFoundException;
import com.forum.discussionforum.mapper.CommentMapper;
import com.forum.discussionforum.payload.PagedResponse;
import com.forum.discussionforum.repository.AnswerRepository;
import com.forum.discussionforum.repository.CommentRepository;
import com.forum.discussionforum.repository.PostRepository;
import com.forum.discussionforum.repository.UserRepository;
import com.forum.discussionforum.service.CommentService;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class CommentServiceImpl implements CommentService {

    private final CommentRepository commentRepository;
    private final PostRepository postRepository;
    private final AnswerRepository answerRepository;
    private final UserRepository userRepository;
    private final CommentMapper commentMapper;

    public CommentServiceImpl(
            CommentRepository commentRepository,
            PostRepository postRepository,
            AnswerRepository answerRepository,
            UserRepository userRepository,
            CommentMapper commentMapper
    ) {
        this.commentRepository = commentRepository;
        this.postRepository = postRepository;
        this.answerRepository = answerRepository;
        this.userRepository = userRepository;
        this.commentMapper = commentMapper;
    }

    @Override
    @Transactional
    public CommentResponse addCommentToPost(Long postId, CommentCreateRequest request) {
        Post post = getPostEntity(postId);
        User author = getUserEntity(request.getAuthorId());
        Comment parentComment = resolveParentCommentForPost(postId, request.getParentCommentId());
        Comment comment = commentMapper.toPostComment(request, author, post, parentComment);
        return commentMapper.toResponse(commentRepository.save(comment));
    }

    @Override
    @Transactional
    public CommentResponse addCommentToAnswer(Long answerId, CommentCreateRequest request) {
        Answer answer = getAnswerEntity(answerId);
        User author = getUserEntity(request.getAuthorId());
        Comment parentComment = resolveParentCommentForAnswer(answerId, request.getParentCommentId());
        Comment comment = commentMapper.toAnswerComment(request, author, answer, parentComment);
        return commentMapper.toResponse(commentRepository.save(comment));
    }

    @Override
    @Transactional
    public CommentResponse updateComment(Long commentId, CommentUpdateRequest request) {
        Comment comment = getCommentEntity(commentId);
        commentMapper.updateEntity(comment, request);
        return commentMapper.toResponse(commentRepository.save(comment));
    }

    @Override
    @Transactional
    public void deleteComment(Long commentId) {
        Comment comment = getCommentEntity(commentId);
        commentRepository.delete(comment);
    }

    @Override
    public PagedResponse<CommentResponse> getCommentsByPostId(
            Long postId,
            int page,
            int size,
            String sortBy,
            String sortDir
    ) {
        getPostEntity(postId);
        Pageable pageable = PageableUtils.buildPageable(
                page,
                size,
                sortBy,
                sortDir,
                AppConstants.COMMENT_SORT_FIELDS
        );
        Page<Comment> comments = commentRepository.findByPostIdAndParentCommentIsNull(postId, pageable);
        List<CommentResponse> content = comments.getContent().stream()
                .map(commentMapper::toResponse)
                .toList();

        return PagedResponse.of(comments, content);
    }

    @Override
    public PagedResponse<CommentResponse> getCommentsByAnswerId(
            Long answerId,
            int page,
            int size,
            String sortBy,
            String sortDir
    ) {
        getAnswerEntity(answerId);
        Pageable pageable = PageableUtils.buildPageable(
                page,
                size,
                sortBy,
                sortDir,
                AppConstants.COMMENT_SORT_FIELDS
        );
        Page<Comment> comments = commentRepository.findByAnswerIdAndParentCommentIsNull(answerId, pageable);
        List<CommentResponse> content = comments.getContent().stream()
                .map(commentMapper::toResponse)
                .toList();

        return PagedResponse.of(comments, content);
    }

    @Override
    public PagedResponse<CommentResponse> getRepliesByCommentId(
            Long commentId,
            int page,
            int size,
            String sortBy,
            String sortDir
    ) {
        getCommentEntity(commentId);
        Pageable pageable = PageableUtils.buildPageable(
                page,
                size,
                sortBy,
                sortDir,
                AppConstants.COMMENT_SORT_FIELDS
        );
        Page<Comment> comments = commentRepository.findByParentCommentId(commentId, pageable);
        List<CommentResponse> content = comments.getContent().stream()
                .map(commentMapper::toResponse)
                .toList();

        return PagedResponse.of(comments, content);
    }

    @Override
    @Transactional
    public CommentResponse voteComment(Long commentId, int voteChange) {
        validateVoteChange(voteChange);
        Comment comment = getCommentEntity(commentId);
        comment.setVoteCount(comment.getVoteCount() + voteChange);
        return commentMapper.toResponse(commentRepository.save(comment));
    }

    private Comment resolveParentCommentForPost(Long postId, Long parentCommentId) {
        if (parentCommentId == null) {
            return null;
        }

        Comment parentComment = getCommentEntity(parentCommentId);
        if (parentComment.getPost() == null || !parentComment.getPost().getId().equals(postId)) {
            throw new BadRequestException("Parent comment does not belong to this post.");
        }

        return parentComment;
    }

    private Comment resolveParentCommentForAnswer(Long answerId, Long parentCommentId) {
        if (parentCommentId == null) {
            return null;
        }

        Comment parentComment = getCommentEntity(parentCommentId);
        if (parentComment.getAnswer() == null || !parentComment.getAnswer().getId().equals(answerId)) {
            throw new BadRequestException("Parent comment does not belong to this answer.");
        }

        return parentComment;
    }

    private Comment getCommentEntity(Long commentId) {
        return commentRepository.findById(commentId)
                .orElseThrow(() -> new ResourceNotFoundException("Comment not found with id: " + commentId));
    }

    private Post getPostEntity(Long postId) {
        return postRepository.findById(postId)
                .orElseThrow(() -> new ResourceNotFoundException("Post not found with id: " + postId));
    }

    private Answer getAnswerEntity(Long answerId) {
        return answerRepository.findById(answerId)
                .orElseThrow(() -> new ResourceNotFoundException("Answer not found with id: " + answerId));
    }

    private User getUserEntity(Long userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + userId));
    }

    private void validateVoteChange(int voteChange) {
        if (voteChange != 1 && voteChange != -1) {
            throw new BadRequestException("Vote change must be either 1 or -1.");
        }
    }
}
