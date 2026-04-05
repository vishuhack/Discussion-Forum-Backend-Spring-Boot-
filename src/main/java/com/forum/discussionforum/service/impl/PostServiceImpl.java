package com.forum.discussionforum.service.impl;

import com.forum.discussionforum.config.AppConstants;
import com.forum.discussionforum.config.PageableUtils;
import com.forum.discussionforum.dto.PostCreateRequest;
import com.forum.discussionforum.dto.PostResponse;
import com.forum.discussionforum.dto.PostUpdateRequest;
import com.forum.discussionforum.entity.Post;
import com.forum.discussionforum.entity.User;
import com.forum.discussionforum.exception.BadRequestException;
import com.forum.discussionforum.exception.ResourceNotFoundException;
import com.forum.discussionforum.mapper.PostMapper;
import com.forum.discussionforum.payload.PagedResponse;
import com.forum.discussionforum.repository.PostRepository;
import com.forum.discussionforum.repository.UserRepository;
import com.forum.discussionforum.service.PostService;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class PostServiceImpl implements PostService {

    private final PostRepository postRepository;
    private final UserRepository userRepository;
    private final PostMapper postMapper;

    public PostServiceImpl(PostRepository postRepository, UserRepository userRepository, PostMapper postMapper) {
        this.postRepository = postRepository;
        this.userRepository = userRepository;
        this.postMapper = postMapper;
    }

    @Override
    @Transactional
    public PostResponse createPost(PostCreateRequest request) {
        User author = getUserEntity(request.getAuthorId());
        Post post = postMapper.toEntity(request, author);
        return postMapper.toResponse(postRepository.save(post));
    }

    @Override
    @Transactional
    public PostResponse updatePost(Long postId, PostUpdateRequest request) {
        Post post = getPostEntity(postId);
        postMapper.updateEntity(post, request);
        return postMapper.toResponse(postRepository.save(post));
    }

    @Override
    @Transactional
    public void deletePost(Long postId) {
        Post post = getPostEntity(postId);
        postRepository.delete(post);
    }

    @Override
    public PostResponse getPostById(Long postId) {
        return postMapper.toResponse(getPostEntity(postId));
    }

    @Override
    public PagedResponse<PostResponse> getAllPosts(int page, int size, String sortBy, String sortDir) {
        Pageable pageable = PageableUtils.buildPageable(
                page,
                size,
                sortBy,
                sortDir,
                AppConstants.POST_SORT_FIELDS
        );
        Page<Post> posts = postRepository.findAll(pageable);
        List<PostResponse> content = posts.getContent().stream()
                .map(postMapper::toResponse)
                .toList();

        return PagedResponse.of(posts, content);
    }

    @Override
    public PagedResponse<PostResponse> searchPosts(String keyword, int page, int size, String sortBy, String sortDir) {
        if (keyword == null || keyword.trim().isEmpty()) {
            throw new BadRequestException("Keyword is required for searching posts.");
        }

        Pageable pageable = PageableUtils.buildPageable(
                page,
                size,
                sortBy,
                sortDir,
                AppConstants.POST_SORT_FIELDS
        );
        String trimmedKeyword = keyword.trim();
        Page<Post> posts = postRepository.findByTitleContainingIgnoreCaseOrContentContainingIgnoreCase(
                trimmedKeyword,
                trimmedKeyword,
                pageable
        );
        List<PostResponse> content = posts.getContent().stream()
                .map(postMapper::toResponse)
                .toList();

        return PagedResponse.of(posts, content);
    }

    @Override
    @Transactional
    public PostResponse votePost(Long postId, int voteChange) {
        validateVoteChange(voteChange);
        Post post = getPostEntity(postId);
        post.setVoteCount(post.getVoteCount() + voteChange);
        return postMapper.toResponse(postRepository.save(post));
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
