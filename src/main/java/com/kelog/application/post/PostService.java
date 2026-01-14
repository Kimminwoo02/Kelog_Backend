package com.kelog.application.post;

import com.kelog.application.post.dto.command.CreatePostCommand;
import com.kelog.application.post.dto.command.UpdatePostCommand;
import com.kelog.application.post.dto.result.PostResult;
import com.kelog.application.post.mapper.PostMapper;
import com.kelog.domain.post.entity.Post;
import com.kelog.domain.post.entity.Tag;
import com.kelog.domain.post.exception.PostNotFoundException;
import com.kelog.domain.post.repository.PostRepository;
import com.kelog.domain.post.repository.TagRepository;
import com.kelog.domain.post.service.PostDomainService;
import com.kelog.domain.series.entity.Series;
import com.kelog.domain.series.exception.SeriesNotFoundException;
import com.kelog.domain.series.repository.SeriesRepository;
import com.kelog.domain.user.entity.User;
import com.kelog.domain.user.exception.UserNotFoundException;
import com.kelog.domain.user.repository.UserRepository;
import com.kelog.global.exception.ErrorCode;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
public class PostService {

    private final PostRepository postRepository;
    private final UserRepository userRepository;
    private final TagRepository tagRepository;
    private final SeriesRepository seriesRepository;
    private final PostDomainService postDomainService;
    private final PostMapper postMapper;

    /**
     * 게시글 생성
     */
    public PostResult createPost(CreatePostCommand command, Long authorId) {
        User author = userRepository.findById(authorId)
                .orElseThrow(UserNotFoundException::new);

        // 슬러그 생성
        String slug = postDomainService.generateUniqueSlug(command.title());

        // 시리즈 조회 (선택)
        Series series = null;
        if (command.seriesId() != null) {
            series = seriesRepository.findById(command.seriesId())
                    .orElseThrow(SeriesNotFoundException::new);
        }

        // 게시글 생성
        Post post = Post.builder()
                .title(command.title())
                .slug(slug)
                .content(command.content())
                .description(command.description())
                .thumbnail(command.thumbnail())
                .isPublic(command.isPublic() != null ? command.isPublic() : true)
                .author(author)
                .series(series)
                .build();

        // 태그 처리
        Set<Tag> tags = processTagsFromNames(command.tags());
        tags.forEach(post::addTag);

        Post savedPost = postRepository.save(post);

        return postMapper.toResult(savedPost);
    }

    /**
     * 게시글 수정
     */
    public PostResult updatePost(UpdatePostCommand command, Long userId) {
        Post post = postRepository.findById(command.postId())
                .orElseThrow(PostNotFoundException::new);

        // 권한 확인
        if (!post.getAuthor().getId().equals(userId)) {
            throw new ForbiddenException(ErrorCode.CANNOT_EDIT_OWN_POST.getMessage());
        }

        // 내용 수정
        post.updateContent(command.title(), command.content(), command.description());

        if (command.thumbnail() != null) {
            post.updateThumbnail(command.thumbnail());
        }

        if (command.isPublic() != null) {
            if (command.isPublic()) {
                post.publish();
            } else {
                post.unpublish();
            }
        }

        // 태그 업데이트
        if (command.tags() != null) {
            post.clearTags();
            Set<Tag> newTags = processTagsFromNames(command.tags());
            newTags.forEach(post::addTag);
        }

        // 시리즈 업데이트
        if (command.seriesId() != null) {
            Series series = seriesRepository.findById(command.seriesId())
                    .orElseThrow(SeriesNotFoundException::new);
            post.setSeries(series);
        } else {
            post.setSeries(null);
        }

        return postMapper.toResult(post);
    }

    /**
     * 게시글 삭제
     */
    public void deletePost(Long postId, Long userId) {
        Post post = postRepository.findById(postId)
                .orElseThrow(PostNotFoundException::new);

        // 권한 확인
        if (!post.getAuthor().getId().equals(userId)) {
            throw new ForbiddenException(ErrorCode.CANNOT_EDIT_OWN_POST.getMessage());
        }

        postRepository.delete(post);
    }

    private Set<Tag> processTagsFromNames(List<String> tagNames) {
        if (tagNames == null || tagNames.isEmpty()) {
            return Set.of();
        }

        return tagNames.stream()
                .map(name -> tagRepository.findByName(name)
                        .orElseGet(() -> tagRepository.save(new Tag(name))))
                .collect(Collectors.toSet());
    }

    public static class ForbiddenException extends RuntimeException {
        public ForbiddenException(String message) {
            super(message);
        }
    }
}
