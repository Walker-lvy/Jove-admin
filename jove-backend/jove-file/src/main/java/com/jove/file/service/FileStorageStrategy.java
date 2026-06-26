package com.jove.file.service;

import org.springframework.web.multipart.MultipartFile;

import java.io.InputStream;

/**
 * 文件存储策略接口
 * <p>
 * 抽象文件上传/下载/删除操作，支持多种存储后端（本地/MinIO/OSS）。
 * </p>
 *
 * @author jove
 */
public interface FileStorageStrategy {

    /**
     * 上传文件
     *
     * @param file       上传的文件
     * @param storedName 存储文件名（UUID）
     * @param subDir     子目录（如日期目录 2024/06/13）
     * @return 存储路径
     */
    String upload(MultipartFile file, String storedName, String subDir);

    /**
     * 获取文件输入流（用于下载）
     *
     * @param filePath 存储路径
     * @return 文件输入流
     */
    InputStream download(String filePath);

    /**
     * 删除文件
     *
     * @param filePath 存储路径
     */
    void delete(String filePath);
}
