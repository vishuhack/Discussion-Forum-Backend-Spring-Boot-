package com.forum.discussionforum;

import static org.hamcrest.Matchers.startsWith;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.LinkedHashMap;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class DiscussionForumApiIntegrationTests {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void shouldExecuteCoreDiscussionForumFlow() throws Exception {
        Long userId = createResourceAndReturnId(
                "/api/users",
                Map.of(
                        "username", "reviewerUser",
                        "email", "reviewer@example.com"
                )
        );

        Long postId = createResourceAndReturnId(
                "/api/posts",
                Map.of(
                        "title", "Spring Boot Review Question",
                        "content", "How do pagination and nested comments work in this capstone backend?",
                        "authorId", userId
                )
        );

        Long answerId = createResourceAndReturnId(
                "/api/posts/" + postId + "/answers",
                Map.of(
                        "content", "They work through Pageable and parentCommentId validation.",
                        "authorId", userId
                )
        );

        Long commentId = createResourceAndReturnId(
                "/api/posts/" + postId + "/comments",
                Map.of(
                        "content", "This is the first post comment.",
                        "authorId", userId
                )
        );

        Map<String, Object> replyRequest = new LinkedHashMap<>();
        replyRequest.put("content", "This is a nested reply.");
        replyRequest.put("authorId", userId);
        replyRequest.put("parentCommentId", commentId);

        mockMvc.perform(post("/api/posts/{postId}/comments", postId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(replyRequest)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.parentComment.id").value(commentId.intValue()))
                .andExpect(jsonPath("$.post.id").value(postId.intValue()));

        mockMvc.perform(post("/api/answers/{answerId}/comments", answerId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "content", "This answer comment is valid.",
                                "authorId", userId
                        ))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.answer.id").value(answerId.intValue()));

        mockMvc.perform(post("/api/posts/{postId}/upvote", postId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.voteCount").value(1));

        mockMvc.perform(get("/api/posts/{postId}/answers", postId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].post.id").value(postId.intValue()));

        mockMvc.perform(get("/api/comments/{commentId}/replies", commentId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].parentComment.id").value(commentId.intValue()));

        mockMvc.perform(get("/api/posts/search")
                        .param("keyword", "Spring")
                        .param("sortBy", "createdAt")
                        .param("sortDir", "desc"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].id").value(postId.intValue()));
    }

    @Test
    void shouldReturnStructuredBadRequestForInvalidSortField() throws Exception {
        mockMvc.perform(get("/api/posts")
                        .param("sortBy", "invalidField")
                        .param("sortDir", "asc"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message", startsWith("Invalid sortBy value.")));
    }

    @Test
    void shouldRejectMissingKeywordWithStructuredError() throws Exception {
        mockMvc.perform(get("/api/posts/search"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message").value("Required request parameter 'keyword' is missing."));
    }

    private Long createResourceAndReturnId(String url, Map<String, Object> requestBody) throws Exception {
        MvcResult result = mockMvc.perform(post(url)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(requestBody)))
                .andExpect(status().isCreated())
                .andReturn();

        JsonNode jsonNode = objectMapper.readTree(result.getResponse().getContentAsString());
        return jsonNode.get("id").asLong();
    }
}
