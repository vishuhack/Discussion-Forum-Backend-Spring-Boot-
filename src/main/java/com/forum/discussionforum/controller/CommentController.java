package com.forum.discussionforum.controller;

import com.forum.discussionforum.config.AppConstants;
import com.forum.discussionforum.dto.CommentCreateRequest;
import com.forum.discussionforum.dto.CommentResponse;
import com.forum.discussionforum.dto.CommentUpdateRequest;
import com.forum.discussionforum.payload.ApiResponse;
import com.forum.discussionforum.payload.PagedResponse;
import com.forum.discussionforum.service.CommentService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class CommentController {

    private final CommentService commentService;

    public CommentController(CommentService commentService) {
        this.commentService = commentService;
    }

    @PostMapping("/posts/{postId}/comments")
    public ResponseEntity<CommentResponse> addCommentToPost(
            @PathVariable Long postId,
            @Valid @RequestBody CommentCreateRequest request
    ) {
        return ResponseEntity.status(HttpStatus.CREATED).body(commentService.addCommentToPost(postId, request));
    }

    @GetMapping("/posts/{postId}/comments")
    public ResponseEntity<PagedResponse<CommentResponse>> getCommentsByPostId(
            @PathVariable Long postId,
            @RequestParam(defaultValue = AppConstants.DEFAULT_PAGE_NUMBER) int page,
            @RequestParam(defaultValue = AppConstants.DEFAULT_PAGE_SIZE) int size,
            @RequestParam(defaultValue = AppConstants.DEFAULT_COMMENT_SORT_BY) String sortBy,
            @RequestParam(defaultValue = AppConstants.DEFAULT_SORT_DIRECTION) String sortDir
    ) {
        return ResponseEntity.ok(commentService.getCommentsByPostId(postId, page, size, sortBy, sortDir));
    }

    @PostMapping("/answers/{answerId}/comments")
    public ResponseEntity<CommentResponse> addCommentToAnswer(
            @PathVariable Long answerId,
            @Valid @RequestBody CommentCreateRequest request
    ) {
        return ResponseEntity.status(HttpStatus.CREATED).body(commentService.addCommentToAnswer(answerId, request));
    }

    @GetMapping("/answers/{answerId}/comments")
    public ResponseEntity<PagedResponse<CommentResponse>> getCommentsByAnswerId(
            @PathVariable Long answerId,
            @RequestParam(defaultValue = AppConstants.DEFAULT_PAGE_NUMBER) int page,
            @RequestParam(defaultValue = AppConstants.DEFAULT_PAGE_SIZE) int size,
            @RequestParam(defaultValue = AppConstants.DEFAULT_COMMENT_SORT_BY) String sortBy,
            @RequestParam(defaultValue = AppConstants.DEFAULT_SORT_DIRECTION) String sortDir
    ) {
        return ResponseEntity.ok(commentService.getCommentsByAnswerId(answerId, page, size, sortBy, sortDir));
    }

    @GetMapping("/comments/{commentId}/replies")
    public ResponseEntity<PagedResponse<CommentResponse>> getRepliesByCommentId(
            @PathVariable Long commentId,
            @RequestParam(defaultValue = AppConstants.DEFAULT_PAGE_NUMBER) int page,
            @RequestParam(defaultValue = AppConstants.DEFAULT_PAGE_SIZE) int size,
            @RequestParam(defaultValue = AppConstants.DEFAULT_COMMENT_SORT_BY) String sortBy,
            @RequestParam(defaultValue = AppConstants.DEFAULT_SORT_DIRECTION) String sortDir
    ) {
        return ResponseEntity.ok(commentService.getRepliesByCommentId(commentId, page, size, sortBy, sortDir));
    }

    @PutMapping("/comments/{commentId}")
    public ResponseEntity<CommentResponse> updateComment(
            @PathVariable Long commentId,
            @Valid @RequestBody CommentUpdateRequest request
    ) {
        return ResponseEntity.ok(commentService.updateComment(commentId, request));
    }

    @DeleteMapping("/comments/{commentId}")
    public ResponseEntity<ApiResponse> deleteComment(@PathVariable Long commentId) {
        commentService.deleteComment(commentId);
        return ResponseEntity.ok(ApiResponse.success("Comment deleted successfully."));
    }

    @PostMapping("/comments/{commentId}/upvote")
    public ResponseEntity<CommentResponse> upvoteComment(@PathVariable Long commentId) {
        return ResponseEntity.ok(commentService.voteComment(commentId, 1));
    }

    @PostMapping("/comments/{commentId}/downvote")
    public ResponseEntity<CommentResponse> downvoteComment(@PathVariable Long commentId) {
        return ResponseEntity.ok(commentService.voteComment(commentId, -1));
    }
}
