package com.kelog.interfaces.api.series;

import com.kelog.application.series.SeriesService;
import com.kelog.domain.user.entity.User;
import com.kelog.domain.user.repository.UserRepository;
import com.kelog.interfaces.api.common.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "Series", description = "시리즈 API")
@RestController
@RequestMapping("/api/series")
@RequiredArgsConstructor
public class SeriesController {

    private final SeriesService seriesService;
    private final UserRepository userRepository;

    @Operation(
            summary = "시리즈 상세 조회",
            description = "시리즈 ID로 상세 정보와 포함된 게시글 목록을 조회합니다."
    )
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "200",
                    description = "조회 성공",
                    content = @Content(schema = @Schema(implementation = SeriesService.SeriesResult.class))
            ),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "404",
                    description = "시리즈를 찾을 수 없음"
            )
    })
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<SeriesService.SeriesResult>> getSeries(
            @Parameter(description = "시리즈 ID", example = "1")
            @PathVariable Long id) {
        SeriesService.SeriesResult result = seriesService.getSeries(id);
        return ResponseEntity.ok(ApiResponse.success(result));
    }

    @Operation(
            summary = "사용자 시리즈 목록 조회",
            description = "특정 사용자의 모든 시리즈를 조회합니다."
    )
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "200",
                    description = "조회 성공"
            ),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "404",
                    description = "사용자를 찾을 수 없음"
            )
    })
    @GetMapping("/user/{username}")
    public ResponseEntity<ApiResponse<List<SeriesService.SeriesResult>>> getUserSeries(
            @Parameter(description = "사용자명", example = "johndoe")
            @PathVariable String username) {
        List<SeriesService.SeriesResult> results = seriesService.getUserSeries(username);
        return ResponseEntity.ok(ApiResponse.success(results));
    }

    @Operation(
            summary = "시리즈 생성",
            description = "새 시리즈를 생성합니다. 인증이 필요합니다."
    )
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "201",
                    description = "생성 성공",
                    content = @Content(schema = @Schema(implementation = SeriesService.SeriesResult.class))
            ),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "400",
                    description = "잘못된 요청 (유효성 검증 실패)"
            ),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "401",
                    description = "인증 필요"
            )
    })
    @PostMapping
    public ResponseEntity<ApiResponse<SeriesService.SeriesResult>> createSeries(
            @RequestBody SeriesService.CreateSeriesCommand command,
            @AuthenticationPrincipal UserDetails userDetails) {

        Long userId = getUserId(userDetails);
        SeriesService.SeriesResult result = seriesService.createSeries(command, userId);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("시리즈가 생성되었습니다", result));
    }

    @Operation(
            summary = "시리즈 수정",
            description = "기존 시리즈를 수정합니다. 본인이 생성한 시리즈만 수정할 수 있습니다."
    )
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "200",
                    description = "수정 성공",
                    content = @Content(schema = @Schema(implementation = SeriesService.SeriesResult.class))
            ),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "400",
                    description = "잘못된 요청 (유효성 검증 실패)"
            ),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "401",
                    description = "인증 필요"
            ),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "403",
                    description = "수정 권한 없음"
            ),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "404",
                    description = "시리즈를 찾을 수 없음"
            )
    })
    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<SeriesService.SeriesResult>> updateSeries(
            @Parameter(description = "시리즈 ID", example = "1")
            @PathVariable Long id,
            @RequestBody SeriesService.CreateSeriesCommand command,
            @AuthenticationPrincipal UserDetails userDetails) {

        Long userId = getUserId(userDetails);
        SeriesService.SeriesResult result = seriesService.updateSeries(id, command, userId);

        return ResponseEntity.ok(ApiResponse.success("시리즈가 수정되었습니다", result));
    }

    @Operation(
            summary = "시리즈 삭제",
            description = "시리즈를 삭제합니다. 본인이 생성한 시리즈만 삭제할 수 있습니다. 시리즈 내 게시글은 삭제되지 않습니다."
    )
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "200",
                    description = "삭제 성공"
            ),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "401",
                    description = "인증 필요"
            ),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "403",
                    description = "삭제 권한 없음"
            ),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "404",
                    description = "시리즈를 찾을 수 없음"
            )
    })
    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteSeries(
            @Parameter(description = "시리즈 ID", example = "1")
            @PathVariable Long id,
            @AuthenticationPrincipal UserDetails userDetails) {

        Long userId = getUserId(userDetails);
        seriesService.deleteSeries(id, userId);

        return ResponseEntity.ok(ApiResponse.success("시리즈가 삭제되었습니다"));
    }

    private Long getUserId(UserDetails userDetails) {
        User user = userRepository.findByUsername(userDetails.getUsername())
                .orElseThrow(() -> new RuntimeException("사용자를 찾을 수 없습니다"));
        return user.getId();
    }
}
