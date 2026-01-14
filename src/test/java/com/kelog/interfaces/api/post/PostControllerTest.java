package com.kelog.interfaces.api.post;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.kelog.application.post.PostQueryService;
import com.kelog.application.post.PostService;
import com.kelog.application.post.dto.result.PostResult;
import com.kelog.domain.user.entity.User;
import com.kelog.domain.user.repository.UserRepository;
import com.kelog.interfaces.api.post.dto.request.PostRequest;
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
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.willDoNothing;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = PostController.class,
        excludeAutoConfiguration = {OAuth2ClientAutoConfiguration.class, OAuth2ResourceServerAutoConfiguration.class})
@Import(TestSecurityConfig.class)
@AutoConfigureMockMvc(addFilters = false)
@DisplayName("PostController")
class PostControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private PostService postService;

    @MockBean
    private PostQueryService postQueryService;

    @MockBean
    private UserRepository userRepository;

    private PostResult createPostResult() {
        return PostResult.builder()
                .id(1L)
                .title("테스트 게시글")
                .slug("test-post")
                .content("테스트 내용입니다.")
                .description("테스트 설명")
                .viewCount(0)
                .isPublic(true)
                .likeCount(0)
                .commentCount(0)
                .authorId(1L)
                .authorUsername("testuser")
                .authorName("테스트유저")
                .tags(List.of("java", "spring"))
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();
    }

    @Nested
    @DisplayName("GET /api/posts")
    class GetPosts {

        @Test
        @DisplayName("게시글 목록을 페이징하여 반환한다")
        void shouldReturnPagedPosts() throws Exception {
            // Given
            PostResult postResult = createPostResult();
            given(postQueryService.getPublicPosts(any(Pageable.class)))
                    .willReturn(new PageImpl<>(List.of(postResult)));

            // When & Then
            mockMvc.perform(get("/api/posts")
                            .param("page", "0")
                            .param("size", "20"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.success").value(true))
                    .andExpect(jsonPath("$.data.content[0].title").value("테스트 게시글"));
        }
    }

    @Nested
    @DisplayName("GET /api/posts/{id}")
    class GetPost {

        @Test
        @DisplayName("ID로 게시글을 조회한다")
        void shouldReturnPostById() throws Exception {
            // Given
            PostResult postResult = createPostResult();
            given(postQueryService.getPost(1L)).willReturn(postResult);

            // When & Then
            mockMvc.perform(get("/api/posts/1"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.success").value(true))
                    .andExpect(jsonPath("$.data.id").value(1))
                    .andExpect(jsonPath("$.data.title").value("테스트 게시글"));
        }
    }

    @Nested
    @DisplayName("GET /api/posts/slug/{slug}")
    class GetPostBySlug {

        @Test
        @DisplayName("Slug로 게시글을 조회한다")
        void shouldReturnPostBySlug() throws Exception {
            // Given
            PostResult postResult = createPostResult();
            given(postQueryService.getPostBySlug("test-post")).willReturn(postResult);

            // When & Then
            mockMvc.perform(get("/api/posts/slug/test-post"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.success").value(true))
                    .andExpect(jsonPath("$.data.slug").value("test-post"));
        }
    }

    @Nested
    @DisplayName("GET /api/posts/search")
    class SearchPosts {

        @Test
        @DisplayName("키워드로 게시글을 검색한다")
        void shouldSearchPostsByKeyword() throws Exception {
            // Given
            PostResult postResult = createPostResult();
            given(postQueryService.searchPosts(eq("Spring"), any(Pageable.class)))
                    .willReturn(new PageImpl<>(List.of(postResult)));

            // When & Then
            mockMvc.perform(get("/api/posts/search")
                            .param("keyword", "Spring"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.success").value(true))
                    .andExpect(jsonPath("$.data.content").isArray());
        }
    }

    @Nested
    @DisplayName("GET /api/posts/tag/{tagName}")
    class GetPostsByTag {

        @Test
        @DisplayName("태그로 게시글을 조회한다")
        void shouldReturnPostsByTag() throws Exception {
            // Given
            PostResult postResult = createPostResult();
            given(postQueryService.getPostsByTag(eq("java"), any(Pageable.class)))
                    .willReturn(new PageImpl<>(List.of(postResult)));

            // When & Then
            mockMvc.perform(get("/api/posts/tag/java"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.success").value(true))
                    .andExpect(jsonPath("$.data.content[0].tags").isArray());
        }
    }

    @Nested
    @DisplayName("POST /api/posts")
    class CreatePost {

        @Test
        @WithMockUser(username = "testuser")
        @DisplayName("인증된 사용자는 게시글을 작성할 수 있다")
        void shouldCreatePost_WhenAuthenticated() throws Exception {
            // Given
            PostRequest request = new PostRequest(
                    "새 게시글",
                    "새 게시글 내용입니다.",
                    "설명",
                    null,
                    true,
                    List.of("java"),
                    null
            );

            User user = User.builder()
                    .id(1L)
                    .username("testuser")
                    .build();

            PostResult postResult = createPostResult();

            given(userRepository.findByUsername("testuser")).willReturn(Optional.of(user));
            given(postService.createPost(any(), eq(1L))).willReturn(postResult);

            // When & Then
            mockMvc.perform(post("/api/posts")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isCreated())
                    .andExpect(jsonPath("$.success").value(true))
                    .andExpect(jsonPath("$.message").value("게시글이 작성되었습니다"));
        }

        @Test
        @WithMockUser(username = "testuser")
        @DisplayName("제목이 비어있으면 400 Bad Request를 반환한다")
        void shouldReturn400_WhenTitleIsEmpty() throws Exception {
            // Given
            PostRequest request = new PostRequest(
                    "",
                    "내용",
                    null,
                    null,
                    null,
                    null,
                    null
            );

            // When & Then
            mockMvc.perform(post("/api/posts")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isBadRequest());
        }
    }

    @Nested
    @DisplayName("PUT /api/posts/{id}")
    class UpdatePost {

        @Test
        @WithMockUser(username = "testuser")
        @DisplayName("본인의 게시글을 수정할 수 있다")
        void shouldUpdatePost_WhenOwner() throws Exception {
            // Given
            PostRequest request = new PostRequest(
                    "수정된 제목",
                    "수정된 내용",
                    null,
                    null,
                    null,
                    null,
                    null
            );

            User user = User.builder()
                    .id(1L)
                    .username("testuser")
                    .build();

            PostResult postResult = createPostResult();

            given(userRepository.findByUsername("testuser")).willReturn(Optional.of(user));
            given(postService.updatePost(any(), eq(1L))).willReturn(postResult);

            // When & Then
            mockMvc.perform(put("/api/posts/1")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.success").value(true))
                    .andExpect(jsonPath("$.message").value("게시글이 수정되었습니다"));
        }
    }

    @Nested
    @DisplayName("DELETE /api/posts/{id}")
    class DeletePost {

        @Test
        @WithMockUser(username = "testuser")
        @DisplayName("본인의 게시글을 삭제할 수 있다")
        void shouldDeletePost_WhenOwner() throws Exception {
            // Given
            User user = User.builder()
                    .id(1L)
                    .username("testuser")
                    .build();

            given(userRepository.findByUsername("testuser")).willReturn(Optional.of(user));
            willDoNothing().given(postService).deletePost(1L, 1L);

            // When & Then
            mockMvc.perform(delete("/api/posts/1"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.success").value(true))
                    .andExpect(jsonPath("$.message").value("게시글이 삭제되었습니다"));
        }
    }
}
