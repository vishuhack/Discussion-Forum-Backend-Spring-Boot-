package com.forum.discussionforum.service.impl;

import com.forum.discussionforum.config.AppConstants;
import com.forum.discussionforum.config.PageableUtils;
import com.forum.discussionforum.dto.AnswerCreateRequest;
import com.forum.discussionforum.dto.AnswerResponse;
import com.forum.discussionforum.dto.AnswerUpdateRequest;
import com.forum.discussionforum.entity.Answer;
import com.forum.discussionforum.entity.Post;
import com.forum.discussionforum.entity.User;
import com.forum.discussionforum.exception.BadRequestException;
import com.forum.discussionforum.exception.ResourceNotFoundException;
import com.forum.discussionforum.mapper.AnswerMapper;
import com.forum.discussionforum.payload.PagedResponse;
import com.forum.discussionforum.repository.AnswerRepository;
import com.forum.discussionforum.repository.PostRepository;
import com.forum.discussionforum.repository.UserRepository;
import com.forum.discussionforum.service.AnswerService;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class AnswerServiceImpl implements AnswerService {

    private final AnswerRepository answerRepository;
    private final PostRepository postRepository;
    private final UserRepository userRepository;
    private final AnswerMapper answerMapper;

    public AnswerServiceImpl(
            AnswerRepository answerRepository,
            PostRepository postRepository,
            UserRepository userRepository,
            AnswerMapper answerMapper
    ) {
        this.answerRepository = answerRepository;
        this.postRepository = postRepository;
        this.userRepository = userRepository;
        this.answerMapper = answerMapper;
    }

    @Override
    @Transactional
    public AnswerResponse addAnswer(Long postId, AnswerCreateRequest request) {
        Post post = getPostEntity(postId);
        User author = getUserEntity(request.getAuthorId());
        Answer answer = answerMapper.toEntity(request, author, post);
        return answerMapper.toResponse(answerRepository.save(answer));
    }

    @Override
    @Transactional
    public AnswerResponse updateAnswer(Long answerId, AnswerUpdateRequest request) {
        Answer answer = getAnswerEntity(answerId);
        answerMapper.updateEntity(answer, request);
        return answerMapper.toResponse(answerRepository.save(answer));
    }

    @Override
    @Transactional
    public void deleteAnswer(Long answerId) {
        Answer answer = getAnswerEntity(answerId);
        answerRepository.delete(answer);
    }

    @Override
    public PagedResponse<AnswerResponse> getAnswersByPostId(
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
                AppConstants.ANSWER_SORT_FIELDS
        );
        Page<Answer> answers = answerRepository.findByPostId(postId, pageable);
        List<AnswerResponse> content = answers.getContent().stream()
                .map(answerMapper::toResponse)
                .toList();

        return PagedResponse.of(answers, content);
    }

    @Override
    @Transactional
    public AnswerResponse voteAnswer(Long answerId, int voteChange) {
        validateVoteChange(voteChange);
        Answer answer = getAnswerEntity(answerId);
        answer.setVoteCount(answer.getVoteCount() + voteChange);
        return answerMapper.toResponse(answerRepository.save(answer));
    }

    private Answer getAnswerEntity(Long answerId) {
        return answerRepository.findById(answerId)
                .orElseThrow(() -> new ResourceNotFoundException("Answer not found with id: " + answerId));
    }

    private Post getPostEntity(Long postId) {
        return postRepository.findById(postId)
                .orElseThrow(() -> new ResourceNotFoundException("Post not found with id: " + postId));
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
