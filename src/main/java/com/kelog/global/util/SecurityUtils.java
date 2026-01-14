package com.kelog.global.util;

import com.kelog.global.exception.ErrorCode;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;

import java.util.Optional;

/**
 * Spring Security 관련 유틸리티
 * 현재 인증된 사용자 정보를 쉽게 가져올 수 있는 헬퍼 메서드 제공
 *
 * @author Kelog Team
 * @since 1.0.0
 */
@Slf4j
@Component
public class SecurityUtils {

    /**
     * 현재 인증된 사용자의 username을 반환
     *
     * @return username (Optional)
     */
    public static Optional<String> getCurrentUsername() {
        try {
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

            if (authentication == null || !authentication.isAuthenticated()) {
                log.debug("No authenticated user found");
                return Optional.empty();
            }

            Object principal = authentication.getPrincipal();

            if (principal instanceof UserDetails) {
                return Optional.of(((UserDetails) principal).getUsername());
            } else if (principal instanceof String) {
                return Optional.of((String) principal);
            }

            log.warn("Unknown principal type: {}", principal.getClass());
            return Optional.empty();

        } catch (Exception e) {
            log.error("Error getting current username", e);
            return Optional.empty();
        }
    }

    /**
     * 현재 인증된 사용자의 username을 반환 (필수)
     * 인증되지 않은 경우 예외 발생
     *
     * @return username
     * @throws RuntimeException 인증되지 않은 경우
     */
    public static String getCurrentUsernameOrThrow() {
        return getCurrentUsername()
                .orElseThrow(() -> {
                    log.error("No authenticated user found, but required");
                    throw new RuntimeException(ErrorCode.UNAUTHORIZED.getMessage());
                });
    }

    /**
     * 현재 사용자가 인증되었는지 확인
     *
     * @return 인증 여부
     */
    public static boolean isAuthenticated() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        return authentication != null &&
               authentication.isAuthenticated() &&
               !(authentication.getPrincipal() instanceof String &&
                 "anonymousUser".equals(authentication.getPrincipal()));
    }

    /**
     * 현재 사용자가 특정 권한을 가지고 있는지 확인
     *
     * @param authority 확인할 권한
     * @return 권한 보유 여부
     */
    public static boolean hasAuthority(String authority) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null || !authentication.isAuthenticated()) {
            return false;
        }

        return authentication.getAuthorities().stream()
                .anyMatch(grantedAuthority -> grantedAuthority.getAuthority().equals(authority));
    }

    /**
     * 현재 사용자가 관리자인지 확인
     *
     * @return 관리자 여부
     */
    public static boolean isAdmin() {
        return hasAuthority("ROLE_ADMIN");
    }

    /**
     * 현재 사용자가 리소스의 소유자인지 확인
     *
     * @param resourceOwner 리소스 소유자 username
     * @return 소유자 여부
     */
    public static boolean isOwner(String resourceOwner) {
        return getCurrentUsername()
                .map(currentUser -> currentUser.equals(resourceOwner))
                .orElse(false);
    }

    /**
     * 현재 사용자가 리소스 접근 권한이 있는지 확인
     * (소유자이거나 관리자인 경우)
     *
     * @param resourceOwner 리소스 소유자 username
     * @return 접근 권한 여부
     */
    public static boolean canAccess(String resourceOwner) {
        return isAdmin() || isOwner(resourceOwner);
    }

    /**
     * Authentication 객체 반환
     *
     * @return Authentication (Optional)
     */
    public static Optional<Authentication> getAuthentication() {
        try {
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            return Optional.ofNullable(authentication);
        } catch (Exception e) {
            log.error("Error getting authentication", e);
            return Optional.empty();
        }
    }

    /**
     * 로그아웃 (SecurityContext 클리어)
     */
    public static void clearSecurityContext() {
        SecurityContextHolder.clearContext();
        log.debug("Security context cleared");
    }
}
