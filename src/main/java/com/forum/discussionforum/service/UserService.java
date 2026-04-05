package com.forum.discussionforum.service;

import com.forum.discussionforum.dto.UserCreateRequest;
import com.forum.discussionforum.dto.UserResponse;
import com.forum.discussionforum.payload.PagedResponse;

public interface UserService {

    UserResponse createUser(UserCreateRequest request);

    UserResponse getUserById(Long userId);

    PagedResponse<UserResponse> getAllUsers(int page, int size, String sortBy, String sortDir);
}
