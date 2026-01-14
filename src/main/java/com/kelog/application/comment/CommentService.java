package com.kelog.application.comment;

import com.kelog.application.comment.dto.command.CreateCommentCommand;
import com.kelog.application.comment.dto.result.CommentResult;
import com.kelog.application.comment.mapper.CommentMapper;
import com.kelog.domain.comment.entity.Comment;
import com.kelog.domain.comment.exception.CommentNotFoundException;
import com.kelog.domain.comment.repository.CommentRepository;
import com.kelog.domain.post.entity.Post;
import com.kelog.domain.post.exception.PostNotFoundException;
import com.kelog.domain.post.repository.PostRepository;
import com.kelog.domain.user.entity.User;
import com.kelog.domain.user.exception.UserNotFoundException;
import com.kelog.domain.user.repository.UserRepository;
import com.kelog.global.exception.ErrorCode;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
public class CommentService {

    private final CommentRepository commentRepository;
    private final PostRepository postRepository;
    private final UserRepository userRepository;
    private final CommentMapper commentMapper;

    /**
     * 댓글 작성
     */
    public CommentResult createComment(CreateCommentCommand command, Long userId) {
        Post post = postRepository.findById(command.postId())
                .orElseThrow(PostNotFoundException::new);

        User user = userRepository.findById(userId)
                .orElseThrow(UserNotFoundException::new);

        Comment parent = null;
        if (command.parentId() != null) {
            parent = commentRepository.findById(command.parentId())
                    .orElseThrow(CommentNotFoundException::new);
        }

        Comment comment = Comment.builder()
                .content(command.content())
                .post(post)
                .user(user)
                .parent(parent)
                .build();

        Comment savedComment = commentRepository.save(comment);

        return commentMapper.toResult(savedComment);
    }

    /**
     * 댓글 수정
     */
    public CommentResult updateComment(Long commentId, String content, Long userId) {
        Comment comment = commentRepository.findById(commentId)
                .orElseThrow(CommentNotFoundException::new);

        // 권한 확인
        if (!comment.getUser().getId().equals(userId)) {
            throw new ForbiddenException(ErrorCode.CANNOT_DELETE_OWN_COMMENT.getMessage());
        }

        comment.updateContent(content);

        return commentMapper.toResult(comment);
    }

    /**
     * 댓글 삭제
     */
    public void deleteComment(Long commentId, Long userId) {
        Comment comment = commentRepository.findById(commentId)
                .orElseThrow(CommentNotFoundException::new);

        // 권한 확인
        if (!comment.getUser().getId().equals(userId)) {
            throw new ForbiddenException(ErrorCode.CANNOT_DELETE_OWN_COMMENT.getMessage());
        }

        // 대댓글이 있으면 soft delete
        if (!comment.getReplies().isEmpty()) {
            comment.markAsDeleted();
        } else {
            commentRepository.delete(comment);
        }
    }

    /**
     * 게시글의 댓글 목록 조회
     */
    @Transactional(readOnly = true)
    public List<CommentResult> getCommentsByPostId(Long postId) {
        List<Comment> comments = commentRepository.findTopLevelCommentsByPostId(postId);

        return comments.stream()
                .map(comment -> commentMapper.toResult(comment, true))
                .collect(Collectors.toList());
    }

    public static class ForbiddenException extends RuntimeException {
        public ForbiddenException(String message) {
            super(message);
        }
    }
}
