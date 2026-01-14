package com.kelog.interfaces.api.user;

import com.kelog.application.follow.FollowService;
import com.kelog.application.post.PostQueryService;
import com.kelog.application.post.dto.result.PostResult;
import com.kelog.application.user.UserService;
import com.kelog.application.user.dto.command.UpdateProfileCommand;
import com.kelog.application.user.dto.result.UserResult;
import com.kelog.domain.user.entity.User;
import com.kelog.domain.user.repository.UserRepository;
import com.kelog.interfaces.api.common.ApiResponse;
import com.kelog.interfaces.api.common.PageResponse;
import com.kelog.interfaces.api.post.dto.response.PostResponse;
import com.kelog.interfaces.api.user.dto.response.UserResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

@Tag(name = "User", description = "사용자 API")
@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;
    private final PostQueryService postQueryService;
    private final FollowService followService;
    private final UserRepository userRepository;

    @Operation(
            summary = "사용자 프로필 조회",
            description = "사용자명으로 공개 프로필 정보를 조회합니다."
    )
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "200",
                    description = "조회 성공",
                    content = @Content(schema = @Schema(implementation = UserResponse.class))
            ),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "404",
                    description = "사용자를 찾을 수 없음"
            )
    })
    @GetMapping("/{username}")
    public ResponseEntity<ApiResponse<UserResponse>> getUser(
            @Parameter(description = "사용자명", example = "johndoe")
            @PathVariable String username) {
        UserResult result = userService.getUserByUsername(username);
        return ResponseEntity.ok(ApiResponse.success(UserResponse.from(result)));
    }

    @Operation(
            summary = "사용자 게시글 목록 조회",
            description = "특정 사용자가 작성한 공개 게시글 목록을 페이징하여 조회합니다."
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
    @GetMapping("/{username}/posts")
    public ResponseEntity<ApiResponse<PageResponse<PostResponse>>> getUserPosts(
            @Parameter(description = "사용자명", example = "johndoe")
            @PathVariable String username,
            @Parameter(description = "페이지 정보 (page, size, sort)")
            @PageableDefault(size = 20) Pageable pageable) {
        Page<PostResult> results = postQueryService.getUserPosts(username, pageable);
        Page<PostResponse> responses = results.map(PostResponse::from);

        return ResponseEntity.ok(ApiResponse.success(PageResponse.of(responses)));
    }

    @Operation(
            summary = "내 프로필 조회",
            description = "현재 로그인한 사용자의 프로필 정보를 조회합니다. 인증이 필요합니다."
    )
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "200",
                    description = "조회 성공",
                    content = @Content(schema = @Schema(implementation = UserResponse.class))
            ),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "401",
                    description = "인증 필요"
            )
    })
    @GetMapping("/me")
    public ResponseEntity<ApiResponse<UserResponse>> getMyProfile(
            @AuthenticationPrincipal UserDetails userDetails) {
        Long userId = getUserId(userDetails);
        UserResult result = userService.getMyProfile(userId);
        return ResponseEntity.ok(ApiResponse.success(UserResponse.from(result)));
    }

    @Operation(
            summary = "내 프로필 수정",
            description = "현재 로그인한 사용자의 프로필 정보를 수정합니다. 인증이 필요합니다."
    )
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "200",
                    description = "수정 성공",
                    content = @Content(schema = @Schema(implementation = UserResponse.class))
            ),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "401",
                    description = "인증 필요"
            )
    })
    @PutMapping("/me")
    public ResponseEntity<ApiResponse<UserResponse>> updateMyProfile(
            @AuthenticationPrincipal UserDetails userDetails,
            @RequestBody UpdateProfileCommand command) {
        Long userId = getUserId(userDetails);
        UserResult result = userService.updateProfile(userId, command);
        return ResponseEntity.ok(ApiResponse.success("프로필이 수정되었습니다", UserResponse.from(result)));
    }

    @Operation(
            summary = "사용자 팔로우",
            description = "특정 사용자를 팔로우합니다. 인증이 필요합니다."
    )
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "200",
                    description = "팔로우 성공"
            ),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "400",
                    description = "자기 자신을 팔로우할 수 없음"
            ),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "401",
                    description = "인증 필요"
            ),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "404",
                    description = "사용자를 찾을 수 없음"
            ),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "409",
                    description = "이미 팔로우 중"
            )
    })
    @PostMapping("/{username}/follow")
    public ResponseEntity<ApiResponse<FollowService.FollowResult>> follow(
            @Parameter(description = "팔로우할 사용자명", example = "johndoe")
            @PathVariable String username,
            @AuthenticationPrincipal UserDetails userDetails) {
        Long userId = getUserId(userDetails);
        FollowService.FollowResult result = followService.follow(userId, username);
        return ResponseEntity.ok(ApiResponse.success("팔로우했습니다", result));
    }

    @Operation(
            summary = "사용자 언팔로우",
            description = "특정 사용자를 언팔로우합니다. 인증이 필요합니다."
    )
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "200",
                    description = "언팔로우 성공"
            ),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "401",
                    description = "인증 필요"
            ),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "404",
                    description = "사용자를 찾을 수 없음 또는 팔로우 관계 없음"
            )
    })
    @DeleteMapping("/{username}/follow")
    public ResponseEntity<ApiResponse<FollowService.FollowResult>> unfollow(
            @Parameter(description = "언팔로우할 사용자명", example = "johndoe")
            @PathVariable String username,
            @AuthenticationPrincipal UserDetails userDetails) {
        Long userId = getUserId(userDetails);
        FollowService.FollowResult result = followService.unfollow(userId, username);
        return ResponseEntity.ok(ApiResponse.success("언팔로우했습니다", result));
    }

    private Long getUserId(UserDetails userDetails) {
        User user = userRepository.findByUsername(userDetails.getUsername())
                .orElseThrow(() -> new RuntimeException("사용자를 찾을 수 없습니다"));
        return user.getId();
    }
}
