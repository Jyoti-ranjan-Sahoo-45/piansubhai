package com.biowaste.controller;

import com.biowaste.model.dto.response.ApiResponse;
import com.biowaste.service.FileStorageService;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.Resource;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.Map;

@RestController
@RequestMapping("/api/files")
@RequiredArgsConstructor
public class FileUploadController {

    private final FileStorageService fileStorageService;

    @PostMapping("/upload")
    public ResponseEntity<ApiResponse<Map<String, String>>> uploadFile(@RequestParam("file") MultipartFile file) {
        String filePath = fileStorageService.storeFile(file);
        return ResponseEntity.ok(ApiResponse.success(Map.of("path", filePath)));
    }

    @GetMapping("/{year}/{month}/{filename}")
    public ResponseEntity<Resource> getFile(@PathVariable String year,
                                            @PathVariable String month,
                                            @PathVariable String filename) {
        Resource resource = fileStorageService.loadFile("uploads/images/" + year + "/" + month + "/" + filename);
        return ResponseEntity.ok()
                .contentType(MediaType.IMAGE_JPEG)
                .body(resource);
    }
}
