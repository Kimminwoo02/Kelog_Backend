package com.kelog.domain.post.service;

import com.kelog.domain.post.repository.PostRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.then;

@ExtendWith(MockitoExtension.class)
@DisplayName("PostDomainService")
class PostDomainServiceTest {

    @Mock
    private PostRepository postRepository;

    @InjectMocks
    private PostDomainService postDomainService;

    @Nested
    @DisplayName("generateUniqueSlug 메서드는")
    class GenerateUniqueSlug {

        @Test
        @DisplayName("중복이 없으면 원본 슬러그를 반환한다")
        void shouldReturnOriginalSlug_WhenNoDuplicate() {
            // Given
            String title = "Hello World";
            given(postRepository.existsBySlug("hello-world")).willReturn(false);

            // When
            String result = postDomainService.generateUniqueSlug(title);

            // Then
            assertThat(result).isEqualTo("hello-world");
            then(postRepository).should().existsBySlug("hello-world");
        }

        @Test
        @DisplayName("중복이 있으면 숫자 접미사를 붙인 슬러그를 반환한다")
        void shouldReturnSlugWithSuffix_WhenDuplicateExists() {
            // Given
            String title = "Hello World";
            given(postRepository.existsBySlug("hello-world")).willReturn(true);
            given(postRepository.existsBySlug("hello-world-1")).willReturn(false);

            // When
            String result = postDomainService.generateUniqueSlug(title);

            // Then
            assertThat(result).isEqualTo("hello-world-1");
        }

        @Test
        @DisplayName("여러 중복이 있으면 사용 가능한 숫자 접미사를 찾아 반환한다")
        void shouldFindAvailableSuffix_WhenMultipleDuplicatesExist() {
            // Given
            String title = "Hello World";
            given(postRepository.existsBySlug("hello-world")).willReturn(true);
            given(postRepository.existsBySlug("hello-world-1")).willReturn(true);
            given(postRepository.existsBySlug("hello-world-2")).willReturn(true);
            given(postRepository.existsBySlug("hello-world-3")).willReturn(false);

            // When
            String result = postDomainService.generateUniqueSlug(title);

            // Then
            assertThat(result).isEqualTo("hello-world-3");
        }

        @Test
        @DisplayName("한글 제목은 랜덤 슬러그로 변환된다")
        void shouldGenerateRandomSlug_WhenKoreanTitle() {
            // Given
            String title = "테스트 포스트";
            given(postRepository.existsBySlug(anyString())).willReturn(false);

            // When
            String result = postDomainService.generateUniqueSlug(title);

            // Then
            assertThat(result).startsWith("post-"); // 한글은 제거되어 랜덤 슬러그 생성
            assertThat(result).hasSize(13); // "post-" + 8자리 UUID
        }
    }

    @Nested
    @DisplayName("validateSlugNotDuplicate 메서드는")
    class ValidateSlugNotDuplicate {

        @Test
        @DisplayName("슬러그가 중복되지 않으면 예외를 던지지 않는다")
        void shouldNotThrowException_WhenSlugIsNotDuplicate() {
            // Given
            String slug = "unique-slug";
            given(postRepository.existsBySlug(slug)).willReturn(false);

            // When & Then
            assertThatCode(() -> postDomainService.validateSlugNotDuplicate(slug))
                    .doesNotThrowAnyException();

            then(postRepository).should().existsBySlug(slug);
        }

        @Test
        @DisplayName("슬러그가 중복되면 DuplicateSlugException을 던진다")
        void shouldThrowException_WhenSlugIsDuplicate() {
            // Given
            String slug = "duplicate-slug";
            given(postRepository.existsBySlug(slug)).willReturn(true);

            // When & Then
            assertThatThrownBy(() -> postDomainService.validateSlugNotDuplicate(slug))
                    .isInstanceOf(PostDomainService.DuplicateSlugException.class);

            then(postRepository).should().existsBySlug(slug);
        }
    }
}
