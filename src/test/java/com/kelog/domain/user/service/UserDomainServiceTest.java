package com.kelog.domain.user.service;

import com.kelog.domain.user.repository.UserRepository;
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
@DisplayName("UserDomainService")
class UserDomainServiceTest {

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private UserDomainService userDomainService;

    @Nested
    @DisplayName("validateEmailNotDuplicate 메서드는")
    class ValidateEmailNotDuplicate {

        @Test
        @DisplayName("이메일이 중복되지 않으면 예외를 던지지 않는다")
        void shouldNotThrowException_WhenEmailIsNotDuplicate() {
            // Given
            String email = "test@test.com";
            given(userRepository.existsByEmail(email)).willReturn(false);

            // When & Then
            assertThatCode(() -> userDomainService.validateEmailNotDuplicate(email))
                    .doesNotThrowAnyException();

            then(userRepository).should().existsByEmail(email);
        }

        @Test
        @DisplayName("이메일이 중복되면 DuplicateEmailException을 던진다")
        void shouldThrowException_WhenEmailIsDuplicate() {
            // Given
            String email = "duplicate@test.com";
            given(userRepository.existsByEmail(email)).willReturn(true);

            // When & Then
            assertThatThrownBy(() -> userDomainService.validateEmailNotDuplicate(email))
                    .isInstanceOf(UserDomainService.DuplicateEmailException.class);

            then(userRepository).should().existsByEmail(email);
        }
    }

    @Nested
    @DisplayName("validateUsernameNotDuplicate 메서드는")
    class ValidateUsernameNotDuplicate {

        @Test
        @DisplayName("사용자명이 중복되지 않으면 예외를 던지지 않는다")
        void shouldNotThrowException_WhenUsernameIsNotDuplicate() {
            // Given
            String username = "newuser";
            given(userRepository.existsByUsername(username)).willReturn(false);

            // When & Then
            assertThatCode(() -> userDomainService.validateUsernameNotDuplicate(username))
                    .doesNotThrowAnyException();

            then(userRepository).should().existsByUsername(username);
        }

        @Test
        @DisplayName("사용자명이 중복되면 DuplicateUsernameException을 던진다")
        void shouldThrowException_WhenUsernameIsDuplicate() {
            // Given
            String username = "existinguser";
            given(userRepository.existsByUsername(username)).willReturn(true);

            // When & Then
            assertThatThrownBy(() -> userDomainService.validateUsernameNotDuplicate(username))
                    .isInstanceOf(UserDomainService.DuplicateUsernameException.class);

            then(userRepository).should().existsByUsername(username);
        }
    }
}
