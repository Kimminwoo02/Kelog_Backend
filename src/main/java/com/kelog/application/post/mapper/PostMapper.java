package com.kelog.application.post.mapper;

import com.kelog.application.post.dto.result.PostResult;
import com.kelog.domain.post.entity.Post;
import org.springframework.stereotype.Component;

@Component
public class PostMapper {

    public PostResult toResult(Post post) {
        PostResult.PostResultBuilder builder = PostResult.builder()
                .id(post.getId())
                .title(post.getTitle())
                .slug(post.getSlug())
                .content(post.getContent())
                .description(post.getDescription())
                .thumbnail(post.getThumbnail())
                .viewCount(post.getViewCount())
                .isPublic(post.getIsPublic())
                .likeCount(post.getLikeCount())
                .commentCount(post.getCommentCount())
                .createdAt(post.getCreatedAt())
                .updatedAt(post.getUpdatedAt());

        if (post.getAuthor() != null) {
            builder.authorId(post.getAuthor().getId())
                   .authorUsername(post.getAuthor().getUsername())
                   .authorName(post.getAuthor().getName())
                   .authorAvatar(post.getAuthor().getAvatar());
        }

        builder.tags(post.getTagNames());

        if (post.getSeries() != null) {
            builder.seriesId(post.getSeries().getId())
                   .seriesTitle(post.getSeries().getTitle());
        }

        return builder.build();
    }
}
