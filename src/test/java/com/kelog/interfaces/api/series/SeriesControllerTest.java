package com.kelog.interfaces.api.series;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.kelog.application.series.SeriesService;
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

@WebMvcTest(controllers = SeriesController.class,
        excludeAutoConfiguration = {OAuth2ClientAutoConfiguration.class, OAuth2ResourceServerAutoConfiguration.class})
@Import(TestSecurityConfig.class)
@AutoConfigureMockMvc(addFilters = false)
@DisplayName("SeriesController")
class SeriesControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private SeriesService seriesService;

    @MockBean
    private UserRepository userRepository;

    private SeriesService.SeriesResult createSeriesResult() {
        return SeriesService.SeriesResult.builder()
                .id(1L)
                .title("Spring Boot 시리즈")
                .description("Spring Boot 학습 시리즈입니다.")
                .postCount(5)
                .userId(1L)
                .username("testuser")
                .createdAt(LocalDateTime.now())
                .build();
    }

    @Nested
    @DisplayName("GET /api/series/{id}")
    class GetSeries {

        @Test
        @DisplayName("시리즈를 조회한다")
        void shouldReturnSeries() throws Exception {
            // Given
            SeriesService.SeriesResult seriesResult = createSeriesResult();
            given(seriesService.getSeries(1L)).willReturn(seriesResult);

            // When & Then
            mockMvc.perform(get("/api/series/1"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.success").value(true))
                    .andExpect(jsonPath("$.data.title").value("Spring Boot 시리즈"));
        }
    }

    @Nested
    @DisplayName("GET /api/series/user/{username}")
    class GetUserSeries {

        @Test
        @DisplayName("사용자의 시리즈 목록을 조회한다")
        void shouldReturnUserSeries() throws Exception {
            // Given
            SeriesService.SeriesResult seriesResult = createSeriesResult();
            given(seriesService.getUserSeries("testuser")).willReturn(List.of(seriesResult));

            // When & Then
            mockMvc.perform(get("/api/series/user/testuser"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.success").value(true))
                    .andExpect(jsonPath("$.data[0].title").value("Spring Boot 시리즈"));
        }
    }

    @Nested
    @DisplayName("POST /api/series")
    class CreateSeries {

        @Test
        @WithMockUser(username = "testuser")
        @DisplayName("시리즈를 생성한다")
        void shouldCreateSeries() throws Exception {
            // Given
            SeriesService.CreateSeriesCommand command = SeriesService.CreateSeriesCommand.builder()
                    .title("새 시리즈")
                    .description("새 시리즈 설명")
                    .build();

            User user = User.builder()
                    .id(1L)
                    .username("testuser")
                    .build();

            SeriesService.SeriesResult seriesResult = SeriesService.SeriesResult.builder()
                    .id(1L)
                    .title("새 시리즈")
                    .description("새 시리즈 설명")
                    .userId(1L)
                    .username("testuser")
                    .createdAt(LocalDateTime.now())
                    .build();

            given(userRepository.findByUsername("testuser")).willReturn(Optional.of(user));
            given(seriesService.createSeries(any(), eq(1L))).willReturn(seriesResult);

            // When & Then
            mockMvc.perform(post("/api/series")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(command)))
                    .andExpect(status().isCreated())
                    .andExpect(jsonPath("$.success").value(true))
                    .andExpect(jsonPath("$.message").value("시리즈가 생성되었습니다"));
        }
    }

    @Nested
    @DisplayName("PUT /api/series/{id}")
    class UpdateSeries {

        @Test
        @WithMockUser(username = "testuser")
        @DisplayName("시리즈를 수정한다")
        void shouldUpdateSeries() throws Exception {
            // Given
            SeriesService.CreateSeriesCommand command = SeriesService.CreateSeriesCommand.builder()
                    .title("수정된 시리즈")
                    .description("수정된 설명")
                    .build();

            User user = User.builder()
                    .id(1L)
                    .username("testuser")
                    .build();

            SeriesService.SeriesResult seriesResult = SeriesService.SeriesResult.builder()
                    .id(1L)
                    .title("수정된 시리즈")
                    .description("수정된 설명")
                    .userId(1L)
                    .username("testuser")
                    .createdAt(LocalDateTime.now())
                    .build();

            given(userRepository.findByUsername("testuser")).willReturn(Optional.of(user));
            given(seriesService.updateSeries(eq(1L), any(), eq(1L))).willReturn(seriesResult);

            // When & Then
            mockMvc.perform(put("/api/series/1")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(command)))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.success").value(true))
                    .andExpect(jsonPath("$.message").value("시리즈가 수정되었습니다"));
        }
    }

    @Nested
    @DisplayName("DELETE /api/series/{id}")
    class DeleteSeries {

        @Test
        @WithMockUser(username = "testuser")
        @DisplayName("시리즈를 삭제한다")
        void shouldDeleteSeries() throws Exception {
            // Given
            User user = User.builder()
                    .id(1L)
                    .username("testuser")
                    .build();

            given(userRepository.findByUsername("testuser")).willReturn(Optional.of(user));
            willDoNothing().given(seriesService).deleteSeries(1L, 1L);

            // When & Then
            mockMvc.perform(delete("/api/series/1"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.success").value(true))
                    .andExpect(jsonPath("$.message").value("시리즈가 삭제되었습니다"));
        }
    }
}
