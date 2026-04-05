package com.forum.discussionforum.service.impl;

import com.forum.discussionforum.config.AppConstants;
import com.forum.discussionforum.config.PageableUtils;
import com.forum.discussionforum.dto.UserCreateRequest;
import com.forum.discussionforum.dto.UserResponse;
import com.forum.discussionforum.entity.User;
import com.forum.discussionforum.exception.BadRequestException;
import com.forum.discussionforum.exception.ResourceNotFoundException;
import com.forum.discussionforum.mapper.UserMapper;
import com.forum.discussionforum.payload.PagedResponse;
import com.forum.discussionforum.repository.UserRepository;
import com.forum.discussionforum.service.UserService;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final UserMapper userMapper;

    public UserServiceImpl(UserRepository userRepository, UserMapper userMapper) {
        this.userRepository = userRepository;
        this.userMapper = userMapper;
    }

    @Override
    @Transactional
    public UserResponse createUser(UserCreateRequest request) {
        String username = request.getUsername().trim();
        String email = request.getEmail().trim().toLowerCase();

        if (userRepository.existsByUsernameIgnoreCase(username)) {
            throw new BadRequestException("Username already exists.");
        }

        if (userRepository.existsByEmailIgnoreCase(email)) {
            throw new BadRequestException("Email already exists.");
        }

        User user = new User();
        user.setUsername(username);
        user.setEmail(email);

        return userMapper.toResponse(userRepository.save(user));
    }

    @Override
    public UserResponse getUserById(Long userId) {
        return userMapper.toResponse(getUserEntity(userId));
    }

    @Override
    public PagedResponse<UserResponse> getAllUsers(int page, int size, String sortBy, String sortDir) {
        Pageable pageable = PageableUtils.buildPageable(
                page,
                size,
                sortBy,
                sortDir,
                AppConstants.USER_SORT_FIELDS
        );
        Page<User> users = userRepository.findAll(pageable);
        List<UserResponse> content = users.getContent().stream()
                .map(userMapper::toResponse)
                .toList();

        return PagedResponse.of(users, content);
    }

    private User getUserEntity(Long userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + userId));
    }
}
