package com.kelog.global.util;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import java.text.Normalizer;
import java.util.Locale;
import java.util.UUID;
import java.util.regex.Pattern;

/**
 * URL Slug 생성 유틸리티
 * 제목을 URL 친화적인 slug로 변환
 *
 * @author Kelog Team
 * @since 1.0.0
 */
@Slf4j
@Component
public class SlugGenerator {

    private static final Pattern NON_LATIN = Pattern.compile("[^\\w-]");
    private static final Pattern WHITESPACE = Pattern.compile("[\\s]");
    private static final Pattern MULTIPLE_HYPHENS = Pattern.compile("-{2,}");
    private static final int MAX_SLUG_LENGTH = 100;

    /**
     * 제목으로부터 Slug 생성
     *
     * @param title 게시글 제목
     * @return URL Slug
     */
    public String generate(String title) {
        if (!StringUtils.hasText(title)) {
            log.warn("Empty title provided, generating random slug");
            return generateRandomSlug();
        }

        try {
            String slug = title.toLowerCase(Locale.ENGLISH);

            // 특수문자 제거 및 정규화
            slug = normalize(slug);

            // 공백을 하이픈으로 변환
            slug = WHITESPACE.matcher(slug).replaceAll("-");

            // 라틴 문자가 아닌 것들 제거
            slug = NON_LATIN.matcher(slug).replaceAll("");

            // 연속된 하이픈을 하나로
            slug = MULTIPLE_HYPHENS.matcher(slug).replaceAll("-");

            // 앞뒤 하이픈 제거
            slug = slug.replaceAll("^-+|-+$", "");

            // 최대 길이 제한
            if (slug.length() > MAX_SLUG_LENGTH) {
                slug = slug.substring(0, MAX_SLUG_LENGTH);
                // 마지막이 하이픈이면 제거
                slug = slug.replaceAll("-+$", "");
            }

            // 빈 문자열이면 랜덤 생성
            if (slug.isEmpty()) {
                log.warn("Generated slug is empty for title: {}, using random slug", title);
                return generateRandomSlug();
            }

            log.debug("Generated slug: {} from title: {}", slug, title);
            return slug;

        } catch (Exception e) {
            log.error("Error generating slug from title: {}", title, e);
            return generateRandomSlug();
        }
    }

    /**
     * 고유한 Slug 생성 (중복 체크용)
     *
     * @param baseSlug 기본 slug
     * @param suffix 접미사 (보통 숫자)
     * @return 접미사가 추가된 slug
     */
    public String generateUnique(String baseSlug, int suffix) {
        return String.format("%s-%d", baseSlug, suffix);
    }

    /**
     * UUID 기반 랜덤 Slug 생성
     */
    public String generateRandomSlug() {
        return "post-" + UUID.randomUUID().toString().substring(0, 8);
    }

    /**
     * 문자열 정규화 (악센트 제거 등)
     */
    private String normalize(String input) {
        String normalized = Normalizer.normalize(input, Normalizer.Form.NFD);
        return normalized.replaceAll("\\p{M}", ""); // 악센트 마크 제거
    }

    /**
     * Slug 유효성 검증
     */
    public boolean isValid(String slug) {
        if (!StringUtils.hasText(slug)) {
            return false;
        }

        // slug는 소문자 알파벳, 숫자, 하이픈만 허용
        return slug.matches(Constants.Regex.SLUG) && slug.length() <= MAX_SLUG_LENGTH;
    }

    /**
     * 제목에서 한글 제거 (영문만 사용)
     */
    private String removeNonLatin(String input) {
        // 한글, 한자 등 제거
        return input.replaceAll("[^a-zA-Z0-9\\s-]", "");
    }
}
