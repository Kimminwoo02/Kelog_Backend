package com.kelog.interfaces.api.auth;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.kelog.application.auth.AuthService;
import com.kelog.application.auth.dto.result.AuthResult;
import com.kelog.interfaces.api.auth.dto.request.LoginRequest;
import com.kelog.interfaces.api.auth.dto.request.RefreshTokenRequest;
import com.kelog.interfaces.api.auth.dto.request.RegisterRequest;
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
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = AuthController.class,
        excludeAutoConfiguration = {OAuth2ClientAutoConfiguration.class, OAuth2ResourceServerAutoConfiguration.class})
@Import(TestSecurityConfig.class)
@AutoConfigureMockMvc(addFilters = false)
@DisplayName("AuthController")
class AuthControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private AuthService authService;

    @Nested
    @DisplayName("POST /api/auth/register")
    class Register {

        @Test
        @DisplayName("유효한 요청이면 201 Created와 JWT 토큰을 반환한다")
        void shouldReturn201_WhenValidRequest() throws Exception {
            // Given
            RegisterRequest request = new RegisterRequest(
                    "testuser",
                    "테스트유저",
                    "test@test.com",
                    "password123"
            );

            AuthResult authResult = AuthResult.builder()
                    .userId(1L)
                    .username("testuser")
                    .name("테스트유저")
                    .email("test@test.com")
                    .accessToken("access-token")
                    .refreshToken("refresh-token")
                    .build();

            given(authService.register(any())).willReturn(authResult);

            // When & Then
            mockMvc.perform(post("/api/auth/register")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isCreated())
                    .andExpect(jsonPath("$.success").value(true))
                    .andExpect(jsonPath("$.data.accessToken").value("access-token"))
                    .andExpect(jsonPath("$.data.refreshToken").value("refresh-token"));
        }

        @Test
        @DisplayName("이메일이 비어있으면 400 Bad Request를 반환한다")
        void shouldReturn400_WhenEmailIsEmpty() throws Exception {
            // Given
            RegisterRequest request = new RegisterRequest(
                    "testuser",
                    "테스트유저",
                    "",
                    "password123"
            );

            // When & Then
            mockMvc.perform(post("/api/auth/register")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isBadRequest());
        }

        @Test
        @DisplayName("비밀번호가 너무 짧으면 400 Bad Request를 반환한다")
        void shouldReturn400_WhenPasswordTooShort() throws Exception {
            // Given
            RegisterRequest request = new RegisterRequest(
                    "testuser",
                    "테스트유저",
                    "test@test.com",
                    "short"
            );

            // When & Then
            mockMvc.perform(post("/api/auth/register")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isBadRequest());
        }
    }

    @Nested
    @DisplayName("POST /api/auth/login")
    class Login {

        @Test
        @DisplayName("유효한 요청이면 200 OK와 JWT 토큰을 반환한다")
        void shouldReturn200_WhenValidCredentials() throws Exception {
            // Given
            LoginRequest request = new LoginRequest("test@test.com", "password123");

            AuthResult authResult = AuthResult.builder()
                    .userId(1L)
                    .username("testuser")
                    .name("테스트유저")
                    .email("test@test.com")
                    .accessToken("access-token")
                    .refreshToken("refresh-token")
                    .build();

            given(authService.login(any())).willReturn(authResult);

            // When & Then
            mockMvc.perform(post("/api/auth/login")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.success").value(true))
                    .andExpect(jsonPath("$.data.accessToken").value("access-token"));
        }

        @Test
        @DisplayName("이메일 형식이 잘못되면 400 Bad Request를 반환한다")
        void shouldReturn400_WhenInvalidEmailFormat() throws Exception {
            // Given
            LoginRequest request = new LoginRequest("invalid-email", "password123");

            // When & Then
            mockMvc.perform(post("/api/auth/login")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isBadRequest());
        }
    }

    @Nested
    @DisplayName("POST /api/auth/refresh")
    class RefreshToken {

        @Test
        @DisplayName("유효한 리프레시 토큰이면 200 OK와 새 토큰을 반환한다")
        void shouldReturn200_WhenValidRefreshToken() throws Exception {
            // Given
            RefreshTokenRequest request = new RefreshTokenRequest("valid-refresh-token");

            AuthResult authResult = AuthResult.builder()
                    .userId(1L)
                    .username("testuser")
                    .name("테스트유저")
                    .email("test@test.com")
                    .accessToken("new-access-token")
                    .refreshToken("new-refresh-token")
                    .build();

            given(authService.refreshToken(any())).willReturn(authResult);

            // When & Then
            mockMvc.perform(post("/api/auth/refresh")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.success").value(true))
                    .andExpect(jsonPath("$.data.accessToken").value("new-access-token"));
        }
    }
}
