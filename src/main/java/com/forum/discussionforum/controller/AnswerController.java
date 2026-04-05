package com.forum.discussionforum.controller;

import com.forum.discussionforum.config.AppConstants;
import com.forum.discussionforum.dto.AnswerCreateRequest;
import com.forum.discussionforum.dto.AnswerResponse;
import com.forum.discussionforum.dto.AnswerUpdateRequest;
import com.forum.discussionforum.payload.ApiResponse;
import com.forum.discussionforum.payload.PagedResponse;
import com.forum.discussionforum.service.AnswerService;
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
public class AnswerController {

    private final AnswerService answerService;

    public AnswerController(AnswerService answerService) {
        this.answerService = answerService;
    }

    @PostMapping("/posts/{postId}/answers")
    public ResponseEntity<AnswerResponse> addAnswer(
            @PathVariable Long postId,
            @Valid @RequestBody AnswerCreateRequest request
    ) {
        return ResponseEntity.status(HttpStatus.CREATED).body(answerService.addAnswer(postId, request));
    }

    @PutMapping("/answers/{answerId}")
    public ResponseEntity<AnswerResponse> updateAnswer(
            @PathVariable Long answerId,
            @Valid @RequestBody AnswerUpdateRequest request
    ) {
        return ResponseEntity.ok(answerService.updateAnswer(answerId, request));
    }

    @DeleteMapping("/answers/{answerId}")
    public ResponseEntity<ApiResponse> deleteAnswer(@PathVariable Long answerId) {
        answerService.deleteAnswer(answerId);
        return ResponseEntity.ok(ApiResponse.success("Answer deleted successfully."));
    }

    @GetMapping("/posts/{postId}/answers")
    public ResponseEntity<PagedResponse<AnswerResponse>> getAnswersByPostId(
            @PathVariable Long postId,
            @RequestParam(defaultValue = AppConstants.DEFAULT_PAGE_NUMBER) int page,
            @RequestParam(defaultValue = AppConstants.DEFAULT_PAGE_SIZE) int size,
            @RequestParam(defaultValue = AppConstants.DEFAULT_ANSWER_SORT_BY) String sortBy,
            @RequestParam(defaultValue = AppConstants.DEFAULT_SORT_DIRECTION) String sortDir
    ) {
        return ResponseEntity.ok(answerService.getAnswersByPostId(postId, page, size, sortBy, sortDir));
    }

    @PostMapping("/answers/{answerId}/upvote")
    public ResponseEntity<AnswerResponse> upvoteAnswer(@PathVariable Long answerId) {
        return ResponseEntity.ok(answerService.voteAnswer(answerId, 1));
    }

    @PostMapping("/answers/{answerId}/downvote")
    public ResponseEntity<AnswerResponse> downvoteAnswer(@PathVariable Long answerId) {
        return ResponseEntity.ok(answerService.voteAnswer(answerId, -1));
    }
}
