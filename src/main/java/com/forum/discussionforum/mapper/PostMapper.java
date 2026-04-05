package com.forum.discussionforum.mapper;

import com.forum.discussionforum.dto.PostCreateRequest;
import com.forum.discussionforum.dto.PostResponse;
import com.forum.discussionforum.dto.PostSummaryResponse;
import com.forum.discussionforum.dto.PostUpdateRequest;
import com.forum.discussionforum.entity.Post;
import com.forum.discussionforum.entity.User;
import org.springframework.stereotype.Component;

@Component
public class PostMapper {

    private final UserMapper userMapper;

    public PostMapper(UserMapper userMapper) {
        this.userMapper = userMapper;
    }

    public Post toEntity(PostCreateRequest request, User author) {
        Post post = new Post();
        post.setTitle(request.getTitle().trim());
        post.setContent(request.getContent().trim());
        post.setVoteCount(0);
        post.setAuthor(author);
        return post;
    }

    public void updateEntity(Post post, PostUpdateRequest request) {
        post.setTitle(request.getTitle().trim());
        post.setContent(request.getContent().trim());
    }

    public PostResponse toResponse(Post post) {
        return PostResponse.builder()
                .id(post.getId())
                .title(post.getTitle())
                .content(post.getContent())
                .voteCount(post.getVoteCount())
                .createdAt(post.getCreatedAt())
                .updatedAt(post.getUpdatedAt())
                .author(userMapper.toResponse(post.getAuthor()))
                .build();
    }

    public PostSummaryResponse toSummaryResponse(Post post) {
        if (post == null) {
            return null;
        }

        return PostSummaryResponse.builder()
                .id(post.getId())
                .title(post.getTitle())
                .build();
    }
}
