package com.kelog.domain.post.vo;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.text.Normalizer;
import java.util.Locale;
import java.util.Objects;
import java.util.UUID;
import java.util.regex.Pattern;

/**
 * Slug Value Object
 * URL 친화적인 슬러그 생성 및 검증을 담당
 */
@Embeddable
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Slug {

    private static final Pattern SLUG_PATTERN =
            Pattern.compile("^[a-z0-9]+(?:-[a-z0-9]+)*$");
    private static final Pattern NON_LATIN = Pattern.compile("[^\\w-]");
    private static final Pattern WHITESPACE = Pattern.compile("[\\s]");
    private static final Pattern MULTIPLE_HYPHENS = Pattern.compile("-{2,}");
    private static final int MAX_SLUG_LENGTH = 100;

    @Column(name = "slug", unique = true, nullable = false)
    private String value;

    private Slug(String value) {
        this.value = value;
    }

    public static Slug of(String slug) {
        validate(slug);
        return new Slug(slug);
    }

    public static Slug fromTitle(String title) {
        if (title == null || title.isBlank()) {
            return generateRandom();
        }

        String slug = title.toLowerCase(Locale.ENGLISH);

        // 정규화 (악센트 제거)
        slug = Normalizer.normalize(slug, Normalizer.Form.NFD);
        slug = slug.replaceAll("\\p{M}", "");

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
            slug = slug.replaceAll("-+$", "");
        }

        // 빈 문자열이면 랜덤 생성
        if (slug.isEmpty()) {
            return generateRandom();
        }

        return new Slug(slug);
    }

    public static Slug generateRandom() {
        return new Slug("post-" + UUID.randomUUID().toString().substring(0, 8));
    }

    public Slug withSuffix(int suffix) {
        return new Slug(this.value + "-" + suffix);
    }

    private static void validate(String value) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("슬러그는 필수입니다");
        }
        if (!SLUG_PATTERN.matcher(value).matches()) {
            throw new IllegalArgumentException("올바른 슬러그 형식이 아닙니다: " + value);
        }
        if (value.length() > MAX_SLUG_LENGTH) {
            throw new IllegalArgumentException("슬러그는 " + MAX_SLUG_LENGTH + "자를 초과할 수 없습니다");
        }
    }

    public boolean isValid() {
        return value != null && SLUG_PATTERN.matcher(value).matches() && value.length() <= MAX_SLUG_LENGTH;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Slug slug)) return false;
        return Objects.equals(value, slug.value);
    }

    @Override
    public int hashCode() {
        return Objects.hash(value);
    }

    @Override
    public String toString() {
        return value;
    }
}
