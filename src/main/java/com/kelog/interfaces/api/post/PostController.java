package com.kelog.interfaces.api.post;

import com.kelog.application.post.PostQueryService;
import com.kelog.application.post.PostService;
import com.kelog.application.post.dto.command.CreatePostCommand;
import com.kelog.application.post.dto.command.UpdatePostCommand;
import com.kelog.application.post.dto.result.PostResult;
import com.kelog.domain.user.entity.User;
import com.kelog.domain.user.repository.UserRepository;
import com.kelog.interfaces.api.common.ApiResponse;
import com.kelog.interfaces.api.common.PageResponse;
import com.kelog.interfaces.api.post.dto.request.PostRequest;
import com.kelog.interfaces.api.post.dto.response.PostResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

@Tag(name = "Post", description = "게시글 API")
@RestController
@RequestMapping("/api/posts")
@RequiredArgsConstructor
public class PostController {

    private final PostService postService;
    private final PostQueryService postQueryService;
    private final UserRepository userRepository;

    @Operation(
            summary = "게시글 목록 조회",
            description = "공개된 모든 게시글을 페이징하여 조회합니다."
    )
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "200",
                    description = "조회 성공"
            )
    })
    @GetMapping
    public ResponseEntity<ApiResponse<PageResponse<PostResponse>>> getPosts(
            @Parameter(description = "페이지 정보 (page, size, sort)")
            @PageableDefault(size = 20) Pageable pageable) {
        Page<PostResult> results = postQueryService.getPublicPosts(pageable);
        Page<PostResponse> responses = results.map(PostResponse::from);

        return ResponseEntity.ok(ApiResponse.success(PageResponse.of(responses)));
    }

    @Operation(
            summary = "게시글 상세 조회 (ID)",
            description = "게시글 ID로 상세 정보를 조회합니다. 조회수가 증가합니다."
    )
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "200",
                    description = "조회 성공",
                    content = @Content(schema = @Schema(implementation = PostResponse.class))
            ),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "404",
                    description = "게시글을 찾을 수 없음"
            )
    })
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<PostResponse>> getPost(
            @Parameter(description = "게시글 ID", example = "1")
            @PathVariable Long id) {
        PostResult result = postQueryService.getPost(id);
        return ResponseEntity.ok(ApiResponse.success(PostResponse.from(result)));
    }

    @Operation(
            summary = "게시글 상세 조회 (Slug)",
            description = "게시글 Slug(URL)로 상세 정보를 조회합니다. 조회수가 증가합니다."
    )
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "200",
                    description = "조회 성공",
                    content = @Content(schema = @Schema(implementation = PostResponse.class))
            ),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "404",
                    description = "게시글을 찾을 수 없음"
            )
    })
    @GetMapping("/slug/{slug}")
    public ResponseEntity<ApiResponse<PostResponse>> getPostBySlug(
            @Parameter(description = "게시글 Slug", example = "my-first-post")
            @PathVariable String slug) {
        PostResult result = postQueryService.getPostBySlug(slug);
        return ResponseEntity.ok(ApiResponse.success(PostResponse.from(result)));
    }

    @Operation(
            summary = "게시글 검색",
            description = "키워드로 게시글을 검색합니다. 제목과 내용에서 검색됩니다."
    )
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "200",
                    description = "검색 성공"
            )
    })
    @GetMapping("/search")
    public ResponseEntity<ApiResponse<PageResponse<PostResponse>>> searchPosts(
            @Parameter(description = "검색 키워드", example = "Spring Boot")
            @RequestParam String keyword,
            @Parameter(description = "페이지 정보 (page, size, sort)")
            @PageableDefault(size = 20) Pageable pageable) {
        Page<PostResult> results = postQueryService.searchPosts(keyword, pageable);
        Page<PostResponse> responses = results.map(PostResponse::from);

        return ResponseEntity.ok(ApiResponse.success(PageResponse.of(responses)));
    }

    @Operation(
            summary = "태그별 게시글 조회",
            description = "특정 태그가 포함된 게시글 목록을 조회합니다."
    )
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "200",
                    description = "조회 성공"
            )
    })
    @GetMapping("/tag/{tagName}")
    public ResponseEntity<ApiResponse<PageResponse<PostResponse>>> getPostsByTag(
            @Parameter(description = "태그명", example = "java")
            @PathVariable String tagName,
            @Parameter(description = "페이지 정보 (page, size, sort)")
            @PageableDefault(size = 20) Pageable pageable) {
        Page<PostResult> results = postQueryService.getPostsByTag(tagName, pageable);
        Page<PostResponse> responses = results.map(PostResponse::from);

        return ResponseEntity.ok(ApiResponse.success(PageResponse.of(responses)));
    }

    @Operation(
            summary = "인기 게시글 조회",
            description = "지정된 기간 동안 인기 있는 게시글을 조회합니다."
    )
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "200",
                    description = "조회 성공"
            )
    })
    @GetMapping("/trending")
    public ResponseEntity<ApiResponse<PageResponse<PostResponse>>> getTrendingPosts(
            @Parameter(description = "조회 기간 (day, week, month, year)", example = "week")
            @RequestParam(defaultValue = "week") String period,
            @Parameter(description = "페이지 정보 (page, size, sort)")
            @PageableDefault(size = 20) Pageable pageable) {
        Page<PostResult> results = postQueryService.getTrendingPosts(period, pageable);
        Page<PostResponse> responses = results.map(PostResponse::from);

        return ResponseEntity.ok(ApiResponse.success(PageResponse.of(responses)));
    }

    @Operation(
            summary = "게시글 작성",
            description = "새 게시글을 작성합니다. 인증이 필요합니다."
    )
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "201",
                    description = "작성 성공",
                    content = @Content(schema = @Schema(implementation = PostResponse.class))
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
    public ResponseEntity<ApiResponse<PostResponse>> createPost(
            @Valid @RequestBody PostRequest request,
            @AuthenticationPrincipal UserDetails userDetails) {

        Long userId = getUserId(userDetails);

        CreatePostCommand command = CreatePostCommand.builder()
                .title(request.title())
                .content(request.content())
                .description(request.description())
                .thumbnail(request.thumbnail())
                .isPublic(request.isPublic())
                .tags(request.tags())
                .seriesId(request.seriesId())
                .build();

        PostResult result = postService.createPost(command, userId);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("게시글이 작성되었습니다", PostResponse.from(result)));
    }

    @Operation(
            summary = "게시글 수정",
            description = "기존 게시글을 수정합니다. 본인이 작성한 글만 수정할 수 있습니다."
    )
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "200",
                    description = "수정 성공",
                    content = @Content(schema = @Schema(implementation = PostResponse.class))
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
                    description = "게시글을 찾을 수 없음"
            )
    })
    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<PostResponse>> updatePost(
            @Parameter(description = "게시글 ID", example = "1")
            @PathVariable Long id,
            @Valid @RequestBody PostRequest request,
            @AuthenticationPrincipal UserDetails userDetails) {

        Long userId = getUserId(userDetails);

        UpdatePostCommand command = UpdatePostCommand.builder()
                .postId(id)
                .title(request.title())
                .content(request.content())
                .description(request.description())
                .thumbnail(request.thumbnail())
                .isPublic(request.isPublic())
                .tags(request.tags())
                .seriesId(request.seriesId())
                .build();

        PostResult result = postService.updatePost(command, userId);

        return ResponseEntity.ok(ApiResponse.success("게시글이 수정되었습니다", PostResponse.from(result)));
    }

    @Operation(
            summary = "게시글 삭제",
            description = "게시글을 삭제합니다. 본인이 작성한 글만 삭제할 수 있습니다."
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
                    description = "게시글을 찾을 수 없음"
            )
    })
    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deletePost(
            @Parameter(description = "게시글 ID", example = "1")
            @PathVariable Long id,
            @AuthenticationPrincipal UserDetails userDetails) {

        Long userId = getUserId(userDetails);
        postService.deletePost(id, userId);

        return ResponseEntity.ok(ApiResponse.success("게시글이 삭제되었습니다"));
    }

    private Long getUserId(UserDetails userDetails) {
        User user = userRepository.findByUsername(userDetails.getUsername())
                .orElseThrow(() -> new RuntimeException("사용자를 찾을 수 없습니다"));
        return user.getId();
    }
}
