package com.jove.file.service;

import com.jove.file.config.FileStorageProperties;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;

/**
 * 本地文件存储策略实现
 *
 * @author jove
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class LocalFileStorageStrategy implements FileStorageStrategy {

    private final FileStorageProperties properties;

    @Override
    public String upload(MultipartFile file, String storedName, String subDir) {
        try {
            Path basePath = Paths.get(properties.getBasePath()).toAbsolutePath().normalize();
            Path targetDir = basePath.resolve(subDir);
            Files.createDirectories(targetDir);

            Path targetFile = targetDir.resolve(storedName);
            try (InputStream is = file.getInputStream()) {
                Files.copy(is, targetFile, StandardCopyOption.REPLACE_EXISTING);
            }

            String relativePath = subDir + "/" + storedName;
            log.info("文件上传成功: {}", relativePath);
            return relativePath;
        } catch (IOException e) {
            throw new RuntimeException("文件上传失败", e);
        }
    }

    @Override
    public InputStream download(String filePath) {
        try {
            Path basePath = Paths.get(properties.getBasePath()).toAbsolutePath().normalize();
            Path file = basePath.resolve(filePath).normalize();

            if (!file.startsWith(basePath)) {
                throw new SecurityException("非法文件路径");
            }

            return new FileInputStream(file.toFile());
        } catch (FileNotFoundException e) {
            throw new RuntimeException("文件不存在: " + filePath, e);
        }
    }

    @Override
    public void delete(String filePath) {
        try {
            Path basePath = Paths.get(properties.getBasePath()).toAbsolutePath().normalize();
            Path file = basePath.resolve(filePath).normalize();

            if (!file.startsWith(basePath)) {
                throw new SecurityException("非法文件路径");
            }

            Files.deleteIfExists(file);
            log.info("文件删除成功: {}", filePath);
        } catch (IOException e) {
            log.warn("文件删除失败: {}", filePath, e);
        }
    }
}
