package com.studio.booking.controller;

import com.studio.booking.common.config.storage.StorageStrategy;
import com.studio.booking.common.result.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

/**
 * 文件上传控制器
 */
@Slf4j
@Tag(name = "文件上传")
@RestController
@RequestMapping("/api/v1/upload")
@RequiredArgsConstructor
public class UploadController {

    // 默认使用本地存储
    @Resource(name = "localStorageStrategy")
    private StorageStrategy storageStrategy;

    @Value("${storage.type:local}")
    private String storageType;

    @Operation(summary = "上传图片")
    @PostMapping("/image")
    public Result<Map<String, String>> uploadImage(@RequestParam("file") MultipartFile file) throws IOException {
        if (file.isEmpty()) {
            return Result.error("文件不能为空");
        }

        // 限制文件大小 10MB
        if (file.getSize() > 10 * 1024 * 1024) {
            return Result.error("文件大小不能超过10MB");
        }

        // 限制文件类型
        String contentType = file.getContentType();
        if (contentType == null || !contentType.startsWith("image/")) {
            return Result.error("只能上传图片文件");
        }

        String url = storageStrategy.upload(file, "images");
        
        Map<String, String> result = new HashMap<>();
        result.put("url", url);
        
        return Result.success(result);
    }

    @Operation(summary = "上传视频")
    @PostMapping("/video")
    public Result<Map<String, String>> uploadVideo(@RequestParam("file") MultipartFile file) throws IOException {
        if (file.isEmpty()) {
            return Result.error("文件不能为空");
        }

        // 限制文件大小 100MB
        if (file.getSize() > 100 * 1024 * 1024) {
            return Result.error("文件大小不能超过100MB");
        }

        // 限制文件类型
        String contentType = file.getContentType();
        if (contentType == null || !contentType.startsWith("video/")) {
            return Result.error("只能上传视频文件");
        }

        String url = storageStrategy.upload(file, "videos");
        
        Map<String, String> result = new HashMap<>();
        result.put("url", url);
        
        return Result.success(result);
    }

    @Operation(summary = "上传文件")
    @PostMapping("/file")
    public Result<Map<String, String>> uploadFile(@RequestParam("file") MultipartFile file) throws IOException {
        if (file.isEmpty()) {
            return Result.error("文件不能为空");
        }

        String url = storageStrategy.upload(file, "files");
        
        Map<String, String> result = new HashMap<>();
        result.put("url", url);
        
        return Result.success(result);
    }
}
