package com.kelog.interfaces.api.common;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.springframework.data.domain.Page;

import java.util.List;

/**
 * 페이징 응답 래퍼
 * Spring Data의 Page 객체를 프론트엔드 친화적인 형태로 변환
 *
 * @author Kelog Team
 * @since 1.0.0
 */
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class PageResponse<T> {

    /**
     * 현재 페이지 데이터
     */
    private List<T> content;

    /**
     * 페이징 메타데이터
     */
    private PageMetadata pageMetadata;

    /**
     * 페이징 메타데이터
     */
    @Getter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class PageMetadata {
        /**
         * 현재 페이지 번호 (0부터 시작)
         */
        private int page;

        /**
         * 페이지 크기
         */
        private int size;

        /**
         * 전체 요소 개수
         */
        private long totalElements;

        /**
         * 전체 페이지 수
         */
        private int totalPages;

        /**
         * 첫 페이지 여부
         */
        private boolean first;

        /**
         * 마지막 페이지 여부
         */
        private boolean last;

        /**
         * 다음 페이지 존재 여부
         */
        private boolean hasNext;

        /**
         * 이전 페이지 존재 여부
         */
        private boolean hasPrevious;
    }

    /**
     * Spring Data Page로부터 PageResponse 생성
     */
    public static <T> PageResponse<T> of(Page<T> page) {
        return PageResponse.<T>builder()
                .content(page.getContent())
                .pageMetadata(PageMetadata.builder()
                        .page(page.getNumber())
                        .size(page.getSize())
                        .totalElements(page.getTotalElements())
                        .totalPages(page.getTotalPages())
                        .first(page.isFirst())
                        .last(page.isLast())
                        .hasNext(page.hasNext())
                        .hasPrevious(page.hasPrevious())
                        .build())
                .build();
    }

    /**
     * Page를 다른 타입으로 변환
     */
    public static <T, R> PageResponse<R> of(Page<T> page, List<R> content) {
        return PageResponse.<R>builder()
                .content(content)
                .pageMetadata(PageMetadata.builder()
                        .page(page.getNumber())
                        .size(page.getSize())
                        .totalElements(page.getTotalElements())
                        .totalPages(page.getTotalPages())
                        .first(page.isFirst())
                        .last(page.isLast())
                        .hasNext(page.hasNext())
                        .hasPrevious(page.hasPrevious())
                        .build())
                .build();
    }

    /**
     * 빈 페이지 응답 생성
     */
    public static <T> PageResponse<T> empty() {
        return PageResponse.<T>builder()
                .content(List.of())
                .pageMetadata(PageMetadata.builder()
                        .page(0)
                        .size(0)
                        .totalElements(0)
                        .totalPages(0)
                        .first(true)
                        .last(true)
                        .hasNext(false)
                        .hasPrevious(false)
                        .build())
                .build();
    }
}
