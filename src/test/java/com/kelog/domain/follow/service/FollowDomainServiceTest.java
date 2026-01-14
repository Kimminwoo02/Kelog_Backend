package com.kelog.domain.follow.service;

import com.kelog.domain.follow.repository.FollowRepository;
import com.kelog.domain.user.entity.User;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.then;

@ExtendWith(MockitoExtension.class)
@DisplayName("FollowDomainService")
class FollowDomainServiceTest {

    @Mock
    private FollowRepository followRepository;

    @InjectMocks
    private FollowDomainService followDomainService;

    @Nested
    @DisplayName("validateCanFollow 메서드는")
    class ValidateCanFollow {

        @Test
        @DisplayName("자기 자신을 팔로우하면 CannotFollowSelfException을 던진다")
        void shouldThrowException_WhenFollowingSelf() {
            // Given
            User user = User.builder()
                    .id(1L)
                    .username("testuser")
                    .email("test@test.com")
                    .build();

            // When & Then
            assertThatThrownBy(() -> followDomainService.validateCanFollow(user, user))
                    .isInstanceOf(FollowDomainService.CannotFollowSelfException.class);
        }

        @Test
        @DisplayName("이미 팔로우 중인 사용자를 팔로우하면 AlreadyFollowingException을 던진다")
        void shouldThrowException_WhenAlreadyFollowing() {
            // Given
            User follower = User.builder()
                    .id(1L)
                    .username("follower")
                    .email("follower@test.com")
                    .build();

            User following = User.builder()
                    .id(2L)
                    .username("following")
                    .email("following@test.com")
                    .build();

            given(followRepository.existsByFollowerAndFollowing(follower, following))
                    .willReturn(true);

            // When & Then
            assertThatThrownBy(() -> followDomainService.validateCanFollow(follower, following))
                    .isInstanceOf(FollowDomainService.AlreadyFollowingException.class);

            then(followRepository).should().existsByFollowerAndFollowing(follower, following);
        }

        @Test
        @DisplayName("팔로우 가능한 경우 예외를 던지지 않는다")
        void shouldNotThrowException_WhenCanFollow() {
            // Given
            User follower = User.builder()
                    .id(1L)
                    .username("follower")
                    .email("follower@test.com")
                    .build();

            User following = User.builder()
                    .id(2L)
                    .username("following")
                    .email("following@test.com")
                    .build();

            given(followRepository.existsByFollowerAndFollowing(follower, following))
                    .willReturn(false);

            // When & Then
            assertThatCode(() -> followDomainService.validateCanFollow(follower, following))
                    .doesNotThrowAnyException();

            then(followRepository).should().existsByFollowerAndFollowing(follower, following);
        }
    }
}
