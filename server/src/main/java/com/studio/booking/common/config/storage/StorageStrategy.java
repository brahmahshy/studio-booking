package com.studio.booking.common.config.storage;

import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;

/**
 * 文件存储策略接口
 */
public interface StorageStrategy {

    /**
     * 上传文件
     */
    String upload(MultipartFile file, String directory) throws IOException;

    /**
     * 上传文件（指定文件名）
     */
    String upload(MultipartFile file, String directory, String fileName) throws IOException;

    /**
     * 删除文件
     */
    boolean delete(String filePath);

    /**
     * 获取文件访问URL
     */
    String getUrl(String filePath);

    /**
     * 获取文件流
     */
    InputStream getInputStream(String filePath) throws IOException;
}
