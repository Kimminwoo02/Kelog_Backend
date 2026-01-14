package com.kelog.application.post;

import com.kelog.application.post.dto.result.PostResult;
import com.kelog.application.post.mapper.PostMapper;
import com.kelog.domain.post.entity.Post;
import com.kelog.domain.post.exception.PostNotFoundException;
import com.kelog.domain.post.repository.PostRepository;
import com.kelog.domain.user.entity.User;
import com.kelog.domain.user.exception.UserNotFoundException;
import com.kelog.domain.user.repository.UserRepository;
import com.kelog.global.exception.ErrorCode;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class PostQueryService {

    private final PostRepository postRepository;
    private final UserRepository userRepository;
    private final PostMapper postMapper;

    /**
     * 게시글 상세 조회
     */
    @Transactional
    public PostResult getPost(Long postId) {
        Post post = postRepository.findByIdWithAuthorAndTags(postId)
                .orElseThrow(PostNotFoundException::new);

        // 조회수 증가
        post.incrementViewCount();

        return postMapper.toResult(post);
    }

    /**
     * 슬러그로 게시글 조회
     */
    @Transactional
    public PostResult getPostBySlug(String slug) {
        Post post = postRepository.findBySlug(slug)
                .orElseThrow(PostNotFoundException::new);

        // 비공개 게시글 처리
        if (!post.getIsPublic()) {
            throw new PrivatePostException(ErrorCode.PRIVATE_POST_ACCESS_DENIED.getMessage());
        }

        // 조회수 증가
        post.incrementViewCount();

        return postMapper.toResult(post);
    }

    /**
     * 공개 게시글 목록 조회
     */
    public Page<PostResult> getPublicPosts(Pageable pageable) {
        return postRepository.findByIsPublicTrueOrderByCreatedAtDesc(pageable)
                .map(postMapper::toResult);
    }

    /**
     * 사용자의 게시글 목록 조회
     */
    public Page<PostResult> getUserPosts(String username, Pageable pageable) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(UserNotFoundException::new);

        return postRepository.findByAuthorAndIsPublicTrue(user, pageable)
                .map(postMapper::toResult);
    }

    /**
     * 제목으로 게시글 검색
     */
    public Page<PostResult> searchPosts(String keyword, Pageable pageable) {
        return postRepository.searchByTitle(keyword, pageable)
                .map(postMapper::toResult);
    }

    /**
     * 태그로 게시글 검색
     */
    public Page<PostResult> getPostsByTag(String tagName, Pageable pageable) {
        return postRepository.findByTagName(tagName, pageable)
                .map(postMapper::toResult);
    }

    /**
     * 트렌딩 게시글 조회
     */
    public Page<PostResult> getTrendingPosts(String period, Pageable pageable) {
        LocalDateTime startDate = switch (period) {
            case "today" -> LocalDateTime.now().minusDays(1);
            case "week" -> LocalDateTime.now().minusWeeks(1);
            case "month" -> LocalDateTime.now().minusMonths(1);
            default -> LocalDateTime.now().minusWeeks(1);
        };

        return postRepository.findTrendingPosts(startDate, pageable)
                .map(postMapper::toResult);
    }

    public static class PrivatePostException extends RuntimeException {
        public PrivatePostException(String message) {
            super(message);
        }
    }
}
