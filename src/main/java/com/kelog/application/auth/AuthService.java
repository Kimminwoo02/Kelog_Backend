package com.kelog.application.auth;

import com.kelog.application.auth.dto.command.LoginCommand;
import com.kelog.application.auth.dto.command.RegisterCommand;
import com.kelog.application.auth.dto.result.AuthResult;
import com.kelog.domain.user.entity.User;
import com.kelog.domain.user.exception.UserNotFoundException;
import com.kelog.domain.user.repository.UserRepository;
import com.kelog.domain.user.service.UserDomainService;
import com.kelog.global.exception.ErrorCode;
import com.kelog.interfaces.security.JwtTokenProvider;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional
public class AuthService {

    private final UserRepository userRepository;
    private final UserDomainService userDomainService;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenProvider jwtTokenProvider;

    /**
     * 회원가입
     */
    public AuthResult register(RegisterCommand command) {
        // 도메인 규칙 검증
        userDomainService.validateEmailNotDuplicate(command.email());
        userDomainService.validateUsernameNotDuplicate(command.username());

        // 사용자 생성
        User user = User.builder()
                .username(command.username())
                .name(command.name())
                .email(command.email())
                .password(passwordEncoder.encode(command.password()))
                .provider(User.AuthProvider.LOCAL)
                .role(User.Role.USER)
                .build();

        User savedUser = userRepository.save(user);

        // 토큰 생성
        String accessToken = jwtTokenProvider.generateAccessToken(savedUser.getUsername());
        String refreshToken = jwtTokenProvider.generateRefreshToken(savedUser.getUsername());

        return AuthResult.builder()
                .userId(savedUser.getId())
                .username(savedUser.getUsername())
                .name(savedUser.getName())
                .email(savedUser.getEmail())
                .accessToken(accessToken)
                .refreshToken(refreshToken)
                .build();
    }

    /**
     * 로그인
     */
    @Transactional(readOnly = true)
    public AuthResult login(LoginCommand command) {
        User user = userRepository.findByEmail(command.email())
                .orElseThrow(() -> new InvalidCredentialsException(ErrorCode.INVALID_CREDENTIALS.getMessage()));

        if (!passwordEncoder.matches(command.password(), user.getPassword())) {
            throw new InvalidCredentialsException(ErrorCode.INVALID_CREDENTIALS.getMessage());
        }

        // 토큰 생성
        String accessToken = jwtTokenProvider.generateAccessToken(user.getUsername());
        String refreshToken = jwtTokenProvider.generateRefreshToken(user.getUsername());

        return AuthResult.builder()
                .userId(user.getId())
                .username(user.getUsername())
                .name(user.getName())
                .email(user.getEmail())
                .accessToken(accessToken)
                .refreshToken(refreshToken)
                .build();
    }

    /**
     * 토큰 갱신
     */
    @Transactional(readOnly = true)
    public AuthResult refreshToken(String refreshToken) {
        if (!jwtTokenProvider.validateToken(refreshToken) || !jwtTokenProvider.isRefreshToken(refreshToken)) {
            throw new InvalidRefreshTokenException(ErrorCode.INVALID_REFRESH_TOKEN.getMessage());
        }

        String username = jwtTokenProvider.getUsernameFromToken(refreshToken);
        User user = userRepository.findByUsername(username)
                .orElseThrow(UserNotFoundException::new);

        String newAccessToken = jwtTokenProvider.generateAccessToken(user.getUsername());
        String newRefreshToken = jwtTokenProvider.generateRefreshToken(user.getUsername());

        return AuthResult.builder()
                .userId(user.getId())
                .username(user.getUsername())
                .name(user.getName())
                .email(user.getEmail())
                .accessToken(newAccessToken)
                .refreshToken(newRefreshToken)
                .build();
    }

    public static class InvalidCredentialsException extends RuntimeException {
        public InvalidCredentialsException(String message) {
            super(message);
        }
    }

    public static class InvalidRefreshTokenException extends RuntimeException {
        public InvalidRefreshTokenException(String message) {
            super(message);
        }
    }
}
