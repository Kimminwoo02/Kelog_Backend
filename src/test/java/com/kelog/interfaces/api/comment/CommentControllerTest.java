package com.kelog.interfaces.api.comment;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.kelog.application.comment.CommentService;
import com.kelog.application.comment.dto.result.CommentResult;
import com.kelog.domain.user.entity.User;
import com.kelog.domain.user.repository.UserRepository;
import com.kelog.interfaces.api.comment.dto.request.CommentRequest;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import com.kelog.config.TestSecurityConfig;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.security.oauth2.client.servlet.OAuth2ClientAutoConfiguration;
import org.springframework.boot.autoconfigure.security.oauth2.resource.servlet.OAuth2ResourceServerAutoConfiguration;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.willDoNothing;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = CommentController.class,
        excludeAutoConfiguration = {OAuth2ClientAutoConfiguration.class, OAuth2ResourceServerAutoConfiguration.class})
@Import(TestSecurityConfig.class)
@AutoConfigureMockMvc(addFilters = false)
@DisplayName("CommentController")
class CommentControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private CommentService commentService;

    @MockBean
    private UserRepository userRepository;

    private CommentResult createCommentResult() {
        return CommentResult.builder()
                .id(1L)
                .content("테스트 댓글입니다.")
                .isDeleted(false)
                .likeCount(0)
                .userId(1L)
                .username("testuser")
                .name("테스트유저")
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .replies(List.of())
                .build();
    }

    @Nested
    @DisplayName("GET /api/comments/post/{postId}")
    class GetCommentsByPostId {

        @Test
        @DisplayName("게시글의 댓글 목록을 조회한다")
        void shouldReturnComments() throws Exception {
            // Given
            CommentResult commentResult = createCommentResult();
            given(commentService.getCommentsByPostId(1L)).willReturn(List.of(commentResult));

            // When & Then
            mockMvc.perform(get("/api/comments/post/1"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.success").value(true))
                    .andExpect(jsonPath("$.data[0].content").value("테스트 댓글입니다."));
        }
    }

    @Nested
    @DisplayName("POST /api/comments/post/{postId}")
    class CreateComment {

        @Test
        @WithMockUser(username = "testuser")
        @DisplayName("댓글을 작성한다")
        void shouldCreateComment() throws Exception {
            // Given
            CommentRequest request = new CommentRequest("새 댓글입니다.", null);

            User user = User.builder()
                    .id(1L)
                    .username("testuser")
                    .build();

            CommentResult commentResult = createCommentResult();

            given(userRepository.findByUsername("testuser")).willReturn(Optional.of(user));
            given(commentService.createComment(any(), eq(1L))).willReturn(commentResult);

            // When & Then
            mockMvc.perform(post("/api/comments/post/1")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isCreated())
                    .andExpect(jsonPath("$.success").value(true))
                    .andExpect(jsonPath("$.message").value("댓글이 작성되었습니다"));
        }

        @Test
        @WithMockUser(username = "testuser")
        @DisplayName("대댓글을 작성한다")
        void shouldCreateReply() throws Exception {
            // Given
            CommentRequest request = new CommentRequest("대댓글입니다.", 1L);

            User user = User.builder()
                    .id(1L)
                    .username("testuser")
                    .build();

            CommentResult commentResult = CommentResult.builder()
                    .id(2L)
                    .content("대댓글입니다.")
                    .parentId(1L)
                    .userId(1L)
                    .username("testuser")
                    .createdAt(LocalDateTime.now())
                    .build();

            given(userRepository.findByUsername("testuser")).willReturn(Optional.of(user));
            given(commentService.createComment(any(), eq(1L))).willReturn(commentResult);

            // When & Then
            mockMvc.perform(post("/api/comments/post/1")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isCreated())
                    .andExpect(jsonPath("$.success").value(true));
        }

        @Test
        @WithMockUser(username = "testuser")
        @DisplayName("댓글 내용이 비어있으면 400 Bad Request를 반환한다")
        void shouldReturn400_WhenContentIsEmpty() throws Exception {
            // Given
            CommentRequest request = new CommentRequest("", null);

            // When & Then
            mockMvc.perform(post("/api/comments/post/1")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isBadRequest());
        }
    }

    @Nested
    @DisplayName("PUT /api/comments/{commentId}")
    class UpdateComment {

        @Test
        @WithMockUser(username = "testuser")
        @DisplayName("본인의 댓글을 수정한다")
        void shouldUpdateComment() throws Exception {
            // Given
            CommentRequest request = new CommentRequest("수정된 댓글입니다.", null);

            User user = User.builder()
                    .id(1L)
                    .username("testuser")
                    .build();

            CommentResult commentResult = CommentResult.builder()
                    .id(1L)
                    .content("수정된 댓글입니다.")
                    .userId(1L)
                    .username("testuser")
                    .createdAt(LocalDateTime.now())
                    .updatedAt(LocalDateTime.now())
                    .build();

            given(userRepository.findByUsername("testuser")).willReturn(Optional.of(user));
            given(commentService.updateComment(eq(1L), eq("수정된 댓글입니다."), eq(1L)))
                    .willReturn(commentResult);

            // When & Then
            mockMvc.perform(put("/api/comments/1")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.success").value(true))
                    .andExpect(jsonPath("$.message").value("댓글이 수정되었습니다"));
        }
    }

    @Nested
    @DisplayName("DELETE /api/comments/{commentId}")
    class DeleteComment {

        @Test
        @WithMockUser(username = "testuser")
        @DisplayName("본인의 댓글을 삭제한다")
        void shouldDeleteComment() throws Exception {
            // Given
            User user = User.builder()
                    .id(1L)
                    .username("testuser")
                    .build();

            given(userRepository.findByUsername("testuser")).willReturn(Optional.of(user));
            willDoNothing().given(commentService).deleteComment(1L, 1L);

            // When & Then
            mockMvc.perform(delete("/api/comments/1"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.success").value(true))
                    .andExpect(jsonPath("$.message").value("댓글이 삭제되었습니다"));
        }
    }
}
