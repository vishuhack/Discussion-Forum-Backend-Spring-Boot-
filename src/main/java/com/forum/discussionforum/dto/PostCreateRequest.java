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
public class PostCreateRequest {

    @NotBlank(message = "Title is required.")
    @Size(min = 5, max = 200, message = "Title must be between 5 and 200 characters.")
    private String title;

    @NotBlank(message = "Content is required.")
    @Size(min = 10, max = 5000, message = "Content must be between 10 and 5000 characters.")
    private String content;

    @NotNull(message = "Author id is required.")
    private Long authorId;
}
