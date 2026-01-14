package com.kelog.domain.post.service;

import com.kelog.domain.post.repository.PostRepository;
import com.kelog.domain.post.vo.Slug;
import com.kelog.global.exception.ErrorCode;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

/**
 * Post 도메인 서비스
 * 게시글 관련 도메인 규칙을 처리
 */
@Service
@RequiredArgsConstructor
public class PostDomainService {

    private final PostRepository postRepository;

    /**
     * 슬러그 중복 확인 및 고유 슬러그 생성
     */
    public String generateUniqueSlug(String title) {
        Slug baseSlug = Slug.fromTitle(title);
        String slug = baseSlug.getValue();

        if (!postRepository.existsBySlug(slug)) {
            return slug;
        }

        // 중복이 있으면 숫자 접미사 추가
        int suffix = 1;
        while (postRepository.existsBySlug(slug + "-" + suffix)) {
            suffix++;
        }

        return slug + "-" + suffix;
    }

    /**
     * 슬러그 중복 확인
     */
    public void validateSlugNotDuplicate(String slug) {
        if (postRepository.existsBySlug(slug)) {
            throw new DuplicateSlugException(ErrorCode.DUPLICATE_SLUG.getMessage());
        }
    }

    /**
     * 슬러그 중복 예외
     */
    public static class DuplicateSlugException extends RuntimeException {
        public DuplicateSlugException(String message) {
            super(message);
        }
    }
}
