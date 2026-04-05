package com.forum.discussionforum.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CommentCreateRequest {

    @NotBlank(message = "Content is required.")
    @Size(min = 1, max = 1000, message = "Content must be between 1 and 1000 characters.")
    private String content;

    @NotNull(message = "Author id is required.")
    private Long authorId;

    private Long parentCommentId;
}
