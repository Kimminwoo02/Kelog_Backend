package com.kelog.interfaces.api.file;

import com.kelog.application.file.FileService;
import com.kelog.application.file.FileService.FileUploadResult;
import com.kelog.interfaces.api.common.ApiResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/files")
@RequiredArgsConstructor
public class FileController {

    private final FileService fileService;

    @PostMapping("/upload")
    public ApiResponse<FileUploadResult> uploadFile(@RequestParam("file") MultipartFile file) {
        FileUploadResult result = fileService.uploadFile(file);
        return ApiResponse.success("파일이 업로드되었습니다", result);
    }

    @GetMapping("/{fileName}")
    public ResponseEntity<byte[]> getFile(@PathVariable String fileName) {
        byte[] fileData = fileService.getFile(fileName);

        String contentType = determineContentType(fileName);

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=\"" + fileName + "\"")
                .contentType(MediaType.parseMediaType(contentType))
                .body(fileData);
    }

    @DeleteMapping("/{fileName}")
    public ApiResponse<Void> deleteFile(@PathVariable String fileName) {
        fileService.deleteFile(fileName);
        return ApiResponse.success("파일이 삭제되었습니다", null);
    }

    private String determineContentType(String fileName) {
        String lowerName = fileName.toLowerCase();
        if (lowerName.endsWith(".png")) return "image/png";
        if (lowerName.endsWith(".jpg") || lowerName.endsWith(".jpeg")) return "image/jpeg";
        if (lowerName.endsWith(".gif")) return "image/gif";
        if (lowerName.endsWith(".webp")) return "image/webp";
        if (lowerName.endsWith(".svg")) return "image/svg+xml";
        if (lowerName.endsWith(".pdf")) return "application/pdf";
        return "application/octet-stream";
    }
}
