package com.kelog.interfaces.api.post.dto.request;

import com.kelog.global.util.Constants;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.util.List;

@Schema(description = "게시글 작성/수정 요청")
public record PostRequest(
        @Schema(description = "게시글 제목", example = "Spring Boot 시작하기", required = true)
        @NotBlank(message = Constants.ValidationMessages.POST_TITLE_REQUIRED)
        @Size(max = Constants.Defaults.MAX_TITLE_LENGTH, message = Constants.ValidationMessages.POST_TITLE_SIZE)
        String title,

        @Schema(description = "게시글 본문 (Markdown 지원)", example = "# Hello World\n\nSpring Boot로 시작하는 백엔드 개발...", required = true)
        @NotBlank(message = Constants.ValidationMessages.POST_CONTENT_REQUIRED)
        String content,

        @Schema(description = "게시글 요약 설명", example = "Spring Boot의 기본 개념과 시작 방법을 알아봅니다.")
        @Size(max = Constants.Defaults.MAX_DESCRIPTION_LENGTH, message = Constants.ValidationMessages.POST_DESCRIPTION_SIZE)
        String description,

        @Schema(description = "썸네일 이미지 URL", example = "https://example.com/thumbnail.jpg")
        String thumbnail,

        @Schema(description = "공개 여부", example = "true", defaultValue = "true")
        Boolean isPublic,

        @Schema(description = "태그 목록", example = "[\"java\", \"spring\", \"backend\"]")
        List<String> tags,

        @Schema(description = "시리즈 ID (선택)", example = "1")
        Long seriesId
) {
    public PostRequest {
        if (isPublic == null) {
            isPublic = true;
        }
        if (tags == null) {
            tags = List.of();
        }
    }
}
