package com.kelog.interfaces.api.post.dto.response;

import com.kelog.application.post.dto.result.PostResult;

import java.time.LocalDateTime;
import java.util.List;

public record PostResponse(
        Long id,
        String title,
        String slug,
        String content,
        String description,
        String thumbnail,
        Integer viewCount,
        Boolean isPublic,
        Integer likeCount,
        Integer commentCount,
        LocalDateTime createdAt,
        LocalDateTime updatedAt,
        AuthorInfo author,
        List<String> tags,
        SeriesInfo series
) {
    public record AuthorInfo(
            Long id,
            String username,
            String name,
            String avatar
    ) {}

    public record SeriesInfo(
            Long id,
            String title
    ) {}

    public static PostResponse from(PostResult result) {
        AuthorInfo author = null;
        if (result.authorId() != null) {
            author = new AuthorInfo(
                    result.authorId(),
                    result.authorUsername(),
                    result.authorName(),
                    result.authorAvatar()
            );
        }

        SeriesInfo series = null;
        if (result.seriesId() != null) {
            series = new SeriesInfo(
                    result.seriesId(),
                    result.seriesTitle()
            );
        }

        return new PostResponse(
                result.id(),
                result.title(),
                result.slug(),
                result.content(),
                result.description(),
                result.thumbnail(),
                result.viewCount(),
                result.isPublic(),
                result.likeCount(),
                result.commentCount(),
                result.createdAt(),
                result.updatedAt(),
                author,
                result.tags(),
                series
        );
    }
}
