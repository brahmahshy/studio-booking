package com.studio.booking.common.config.storage;

import cn.hutool.core.io.FileUtil;
import cn.hutool.core.util.StrUtil;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.UUID;

/**
 * 本地文件存储策略
 */
@Component("localStorageStrategy")
public class LocalStorageStrategy implements StorageStrategy {

    @Value("${storage.local.path:./uploads}")
    private String basePath;

    @Value("${storage.local.prefix:/uploads}")
    private String prefix;

    @Override
    public String upload(MultipartFile file, String directory) throws IOException {
        String originalFilename = file.getOriginalFilename();
        String extension = "";
        if (originalFilename != null && originalFilename.contains(".")) {
            extension = originalFilename.substring(originalFilename.lastIndexOf("."));
        }
        String fileName = UUID.randomUUID().toString().replace("-", "") + extension;
        return upload(file, directory, fileName);
    }

    @Override
    public String upload(MultipartFile file, String directory, String fileName) throws IOException {
        // 生成日期目录
        String datePath = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy/MM/dd"));
        String fullDirectory = basePath + File.separator + directory + File.separator + datePath;

        // 创建目录
        Path path = Paths.get(fullDirectory);
        if (!Files.exists(path)) {
            Files.createDirectories(path);
        }

        // 保存文件
        String filePath = fullDirectory + File.separator + fileName;
        File destFile = new File(filePath);
        file.transferTo(destFile);

        // 返回访问路径
        return prefix + "/" + directory + "/" + datePath + "/" + fileName;
    }

    @Override
    public boolean delete(String filePath) {
        if (StrUtil.isBlank(filePath)) {
            return false;
        }

        try {
            // 移除前缀
            String relativePath = filePath;
            if (filePath.startsWith(prefix)) {
                relativePath = filePath.substring(prefix.length());
            }

            String fullPath = basePath + relativePath;
            File file = new File(fullPath);
            if (file.exists()) {
                return file.delete();
            }
        } catch (Exception e) {
            // 忽略删除失败
        }
        return false;
    }

    @Override
    public String getUrl(String filePath) {
        return filePath;
    }

    @Override
    public InputStream getInputStream(String filePath) throws IOException {
        String fullPath = basePath + filePath;
        return Files.newInputStream(Paths.get(fullPath));
    }
}
