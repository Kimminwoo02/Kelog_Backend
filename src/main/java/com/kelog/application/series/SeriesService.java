package com.kelog.application.series;

import com.kelog.domain.post.entity.Post;
import com.kelog.domain.post.repository.PostRepository;
import com.kelog.domain.series.entity.Series;
import com.kelog.domain.series.exception.SeriesNotFoundException;
import com.kelog.domain.series.repository.SeriesRepository;
import com.kelog.domain.user.entity.User;
import com.kelog.domain.user.exception.UserNotFoundException;
import com.kelog.domain.user.repository.UserRepository;
import lombok.Builder;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
public class SeriesService {

    private final SeriesRepository seriesRepository;
    private final UserRepository userRepository;
    private final PostRepository postRepository;

    @Builder
    public record SeriesResult(
            Long id,
            String title,
            String description,
            String thumbnail,
            Integer postCount,
            Long userId,
            String username,
            LocalDateTime createdAt
    ) {}

    @Builder
    public record CreateSeriesCommand(
            String title,
            String description,
            String thumbnail
    ) {}

    /**
     * 시리즈 생성
     */
    public SeriesResult createSeries(CreateSeriesCommand command, Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(UserNotFoundException::new);

        Series series = Series.builder()
                .title(command.title())
                .description(command.description())
                .thumbnail(command.thumbnail())
                .user(user)
                .build();

        Series savedSeries = seriesRepository.save(series);

        return toResult(savedSeries);
    }

    /**
     * 시리즈 수정
     */
    public SeriesResult updateSeries(Long seriesId, CreateSeriesCommand command, Long userId) {
        Series series = seriesRepository.findById(seriesId)
                .orElseThrow(SeriesNotFoundException::new);

        if (!series.getUser().getId().equals(userId)) {
            throw new RuntimeException("권한이 없습니다");
        }

        series.updateInfo(command.title(), command.description(), command.thumbnail());

        return toResult(series);
    }

    /**
     * 시리즈 삭제
     */
    public void deleteSeries(Long seriesId, Long userId) {
        Series series = seriesRepository.findById(seriesId)
                .orElseThrow(SeriesNotFoundException::new);

        if (!series.getUser().getId().equals(userId)) {
            throw new RuntimeException("권한이 없습니다");
        }

        seriesRepository.delete(series);
    }

    /**
     * 시리즈 조회
     */
    @Transactional(readOnly = true)
    public SeriesResult getSeries(Long seriesId) {
        Series series = seriesRepository.findById(seriesId)
                .orElseThrow(SeriesNotFoundException::new);

        return toResult(series);
    }

    /**
     * 사용자의 시리즈 목록 조회
     */
    @Transactional(readOnly = true)
    public List<SeriesResult> getUserSeries(String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(UserNotFoundException::new);

        return seriesRepository.findByUserOrderByCreatedAtDesc(user)
                .stream()
                .map(this::toResult)
                .collect(Collectors.toList());
    }

    /**
     * 시리즈의 게시글 목록 조회
     */
    @Transactional(readOnly = true)
    public List<Post> getSeriesPosts(Long seriesId) {
        return postRepository.findBySeriesId(seriesId);
    }

    private SeriesResult toResult(Series series) {
        return SeriesResult.builder()
                .id(series.getId())
                .title(series.getTitle())
                .description(series.getDescription())
                .thumbnail(series.getThumbnail())
                .postCount(series.getPostCount())
                .userId(series.getUser().getId())
                .username(series.getUser().getUsername())
                .createdAt(series.getCreatedAt())
                .build();
    }
}
