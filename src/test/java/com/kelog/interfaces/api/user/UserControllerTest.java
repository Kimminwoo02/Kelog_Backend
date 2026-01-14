package com.kelog.interfaces.api.user;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.kelog.application.follow.FollowService;
import com.kelog.application.post.PostQueryService;
import com.kelog.application.post.dto.result.PostResult;
import com.kelog.application.user.UserService;
import com.kelog.application.user.dto.result.UserResult;
import com.kelog.domain.user.entity.User;
import com.kelog.domain.user.repository.UserRepository;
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
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.BDDMockito.given;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = UserController.class,
        excludeAutoConfiguration = {OAuth2ClientAutoConfiguration.class, OAuth2ResourceServerAutoConfiguration.class})
@Import(TestSecurityConfig.class)
@AutoConfigureMockMvc(addFilters = false)
@DisplayName("UserController")
class UserControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private UserService userService;

    @MockBean
    private PostQueryService postQueryService;

    @MockBean
    private FollowService followService;

    @MockBean
    private UserRepository userRepository;

    private UserResult createUserResult() {
        return UserResult.builder()
                .id(1L)
                .username("testuser")
                .name("테스트유저")
                .email("test@test.com")
                .bio("테스트 소개")
                .followerCount(10L)
                .followingCount(5L)
                .createdAt(LocalDateTime.now())
                .build();
    }

    @Nested
    @DisplayName("GET /api/users/{username}")
    class GetUser {

        @Test
        @DisplayName("사용자명으로 프로필을 조회한다")
        void shouldReturnUserProfile() throws Exception {
            // Given
            UserResult userResult = createUserResult();
            given(userService.getUserByUsername("testuser")).willReturn(userResult);

            // When & Then
            mockMvc.perform(get("/api/users/testuser"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.success").value(true))
                    .andExpect(jsonPath("$.data.username").value("testuser"))
                    .andExpect(jsonPath("$.data.name").value("테스트유저"));
        }
    }

    @Nested
    @DisplayName("GET /api/users/{username}/posts")
    class GetUserPosts {

        @Test
        @DisplayName("사용자의 게시글 목록을 조회한다")
        void shouldReturnUserPosts() throws Exception {
            // Given
            PostResult postResult = PostResult.builder()
                    .id(1L)
                    .title("테스트 게시글")
                    .slug("test-post")
                    .authorUsername("testuser")
                    .createdAt(LocalDateTime.now())
                    .build();

            given(postQueryService.getUserPosts(eq("testuser"), any(Pageable.class)))
                    .willReturn(new PageImpl<>(List.of(postResult)));

            // When & Then
            mockMvc.perform(get("/api/users/testuser/posts"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.success").value(true))
                    .andExpect(jsonPath("$.data.content[0].title").value("테스트 게시글"));
        }
    }

    @Nested
    @DisplayName("GET /api/users/me")
    class GetMyProfile {

        @Test
        @WithMockUser(username = "testuser")
        @DisplayName("내 프로필을 조회한다")
        void shouldReturnMyProfile() throws Exception {
            // Given
            User user = User.builder()
                    .id(1L)
                    .username("testuser")
                    .build();

            UserResult userResult = createUserResult();

            given(userRepository.findByUsername("testuser")).willReturn(Optional.of(user));
            given(userService.getMyProfile(1L)).willReturn(userResult);

            // When & Then
            mockMvc.perform(get("/api/users/me"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.success").value(true))
                    .andExpect(jsonPath("$.data.username").value("testuser"));
        }
    }

    @Nested
    @DisplayName("POST /api/users/{username}/follow")
    class Follow {

        @Test
        @WithMockUser(username = "follower")
        @DisplayName("다른 사용자를 팔로우한다")
        void shouldFollowUser() throws Exception {
            // Given
            User user = User.builder()
                    .id(1L)
                    .username("follower")
                    .build();

            FollowService.FollowResult followResult = FollowService.FollowResult.builder()
                    .isFollowing(true)
                    .followerCount(11L)
                    .followingCount(5L)
                    .build();

            given(userRepository.findByUsername("follower")).willReturn(Optional.of(user));
            given(followService.follow(1L, "testuser")).willReturn(followResult);

            // When & Then
            mockMvc.perform(post("/api/users/testuser/follow"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.success").value(true))
                    .andExpect(jsonPath("$.message").value("팔로우했습니다"));
        }
    }

    @Nested
    @DisplayName("DELETE /api/users/{username}/follow")
    class Unfollow {

        @Test
        @WithMockUser(username = "follower")
        @DisplayName("다른 사용자를 언팔로우한다")
        void shouldUnfollowUser() throws Exception {
            // Given
            User user = User.builder()
                    .id(1L)
                    .username("follower")
                    .build();

            FollowService.FollowResult followResult = FollowService.FollowResult.builder()
                    .isFollowing(false)
                    .followerCount(9L)
                    .followingCount(5L)
                    .build();

            given(userRepository.findByUsername("follower")).willReturn(Optional.of(user));
            given(followService.unfollow(1L, "testuser")).willReturn(followResult);

            // When & Then
            mockMvc.perform(delete("/api/users/testuser/follow"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.success").value(true))
                    .andExpect(jsonPath("$.message").value("언팔로우했습니다"));
        }
    }
}
